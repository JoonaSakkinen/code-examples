// Samuel Paaso, Lauri Kanasaari, Joona Säkkinen

// Pääasiallisesti teimme projektia yhdessä Discordin välityksellä.
// Osa funktioista tehtiin itsenäisesti ja liitettiin projektiin yhdessä.

// Samuel - Otti laitteen kotiinsa ja huolehti testaamisesta sekä jakoi etätyöpöytää Discordissa, kun yhdessä teimme projektia, toimi kirjoittajana.
//          Vastasi nappien ja buzzerin toiminnalisuudesta.

// Lauri - Vastasi uart-kommuniikaatiosta, morsemerkkien näyttämisestä käyttäjälle ja morsemerkkin kääntämisestä takaisin kirjaimiksi.

// Joona - Vastasi algortimista, joka tunnisti merkit liikkeistä. Projektin suunnitelman alustus, jota jatkettiin yhdessä. Loi hyödyllisiä yleisfunktioita
//         projektiin.


/* C Standard library */
#include <stdio.h>
#include <time.h>
#include <string.h>

/* XDCtools files */
#include <xdc/std.h>
#include <xdc/runtime/System.h>

/* BIOS Header files */
#include <ti/sysbios/BIOS.h>
#include <ti/sysbios/knl/Clock.h>
#include <ti/sysbios/knl/Task.h>
#include <ti/drivers/PIN.h>
#include <ti/drivers/pin/PINCC26XX.h>
#include <ti/drivers/I2C.h>
#include <ti/drivers/Power.h>
#include <ti/drivers/power/PowerCC26XX.h>
#include <ti/drivers/UART.h>
#include <ti/drivers/i2c/I2CCC26XX.h>

/* Board Header files */
#include "Board.h"
#include "sensors/mpu9250.h"
#include "sensors/buzzer.h"

/* Task */
#define STACKSIZE 2048
Char sensorTaskStack[STACKSIZE];
Char uartTaskStack[STACKSIZE];
Char taskStack[STACKSIZE];

// state machine

enum state
{
    WAITING, READING = 1, WRITING, MESSAGE_READY
};
enum state programState = READING;

// Global variables

// Variables for writing fuctionality

char morses[50];
uint8_t morsess = 50;
uint8_t morseind = 0;
float spacelimit = 6;
float longlimit = 3;
float shortlimit = 1.5;
uint8_t checkinterval = 100;
uint8_t idlelimit = 15;
uint8_t count = 0;
uint8_t idlecount = 0;
uint8_t valuess = 100;
uint8_t maxess = 5;
float v = 0;
float values[100];
float max = 0;
float maxes[5];
bool silencemode = false;
bool removing_morse_char = false;

// Variables for decode_morse function

char letter_morselist[64] = " ";
char arrived_morsechars[64];

// Variables for UART reading and writing

uint8_t uartBuffer[30];
char echo_msg[30];
char messageOUT[16] = "o\r\n\0";
char input;

uint8_t reading_index = 0;

// Defining struct for each letter and morse combination

typedef struct
{
    char letter;
    char *morse;
} MorseCode;

MorseCode morse_table[] = {
    {'A', ".-"},
    {'B', "-..."},
    {'C', "-.-."},
    {'D', "-.."},
    {'E', "."},
    {'F', "..-."},
    {'G', "--."},
    {'H', "...."},
    {'I', ".."},
    {'J', ".---"},
    {'K', "-.-"},
    {'L', ".-.."},
    {'M', "--"},
    {'N', "-."},
    {'O', "---"},
    {'P', ".--."},
    {'Q', "--.-"},
    {'R', ".-."},
    {'S', "..."},
    {'T', "-"},
    {'U', "..-"},
    {'V', "...-"},
    {'W', ".--"},
    {'X', "-..-"},
    {'Y', "-.--"},
    {'Z', "--.."},
    };

// RTOS variables

static PIN_Handle buttonHandle;
static PIN_State buttonState;
static PIN_Handle ledHandle;
static PIN_State ledState;
static PIN_Handle hMpuPin;
static PIN_State MpuPinState;
static PIN_Handle button2Handle;
static PIN_State button2State;
static PIN_Handle hBuzzer;
static PIN_State sBuzzer;

// Prototypes

void clearList(float *list, uint8_t listsize);
void clearCharList(char *list, uint8_t listsize);
float getAvg(float *list, uint8_t listsize);
void addValue(float *list, uint8_t listsize, float value);
void display_morse(char character);
void sendMessage(char *list, int endpoint);
void beepedee(int startingfreq, int freqchange, uint8_t beepcount, int beeplength,
             int breaklength);
void playBuzzerAndLed(int time, int freq);
void decode_morse(char arrived_morsechars[]);
char morse_to_letter(char *morse, MorseCode *morse_table);
void display_morse_list(char arrived_morsechars[]);

// buttons pins

PIN_Config buttonConfig[] = {
Board_BUTTON0 | PIN_INPUT_EN | PIN_PULLUP | PIN_IRQ_NEGEDGE,
                              PIN_TERMINATE };

PIN_Config button2Config[] = {
Board_BUTTON1 | PIN_INPUT_EN | PIN_PULLUP | PIN_IRQ_NEGEDGE,
                               PIN_TERMINATE };

// Led pin

PIN_Config ledConfig[] = {
Board_LED0 | PIN_GPIO_OUTPUT_EN | PIN_GPIO_LOW | PIN_PUSHPULL | PIN_DRVSTR_MAX,
                           PIN_TERMINATE };

// MPU power pin

static PIN_Config MpuPinConfig[] = {
Board_MPU_POWER | PIN_GPIO_OUTPUT_EN | PIN_GPIO_HIGH | PIN_PUSHPULL
                                             | PIN_DRVSTR_MAX,
                                     PIN_TERMINATE };

// Buzzer pin

PIN_Config cBuzzer[] = {
        Board_BUZZER | PIN_GPIO_OUTPUT_EN | PIN_GPIO_LOW | PIN_PUSHPULL
                | PIN_DRVSTR_MAX,
        PIN_TERMINATE };

// MPU uses its own I2C interface

static const I2CCC26XX_I2CPinCfg i2cMPUCfg = { .pinSDA = Board_I2C0_SDA1,
                                               .pinSCL = Board_I2C0_SCL1 };

// Interupt handler for buttons

void buttonFxn(PIN_Handle handle, PIN_Id pinId)
{
    if (programState == WRITING)
    {
        programState = MESSAGE_READY;
    }
    else
    {
        if (silencemode == false)
        {
            silencemode = true;
        }
        else if (silencemode == true)
        {
            silencemode = false;
        }
    }
}

void button2Fxn(PIN_Handle handle, PIN_Id pinId)
{
    if (programState != WRITING)
    {
        programState = WRITING;
    }
    else
    {
        if (morseind > 0)
        {
            removing_morse_char = true;
        }
    }
}

// uartTask

void uartTaskFxn(UArg arg0, UArg arg1)
{

// UART library settings

    UART_Handle uart;
    UART_Params uartParams;

// Initialation of UART communication

    UART_Params_init(&uartParams);
    uartParams.writeDataMode = UART_DATA_TEXT;
    uartParams.readDataMode = UART_DATA_TEXT;
    uartParams.readEcho = UART_ECHO_OFF;
    uartParams.readMode = UART_MODE_BLOCKING;
    uartParams.baudRate = 9600;
    uartParams.dataLength = UART_LEN_8;
    uartParams.parityType = UART_PAR_NONE;
    uartParams.stopBits = UART_STOP_ONE;
    uartParams.readTimeout = 1000000 / Clock_tickPeriod;


    uint8_t space_index = 0;
    char arrived_morsechars[16] = "";

    uart = UART_open(Board_UART0, &uartParams);
    if (uart == NULL)
    {
        System_abort("Error opening the UART");
    }

    while (1)
    {

        if (programState == MESSAGE_READY)
        {

            uint8_t i;
            for (i = 0; i < morseind; i++)
            {

                if (morses[i] == ' ')
                {
                    messageOUT[0] = ' ';
                    UART_write(uart, messageOUT, strlen(messageOUT) + 1);
                }
                else if (morses[i] == '-')
                {
                    messageOUT[0] = '-';
                    UART_write(uart, messageOUT, strlen(messageOUT) + 1);
                }
                else
                {
                    messageOUT[0] = '.';
                    UART_write(uart, messageOUT, strlen(messageOUT) + 1);
                }

                System_flush();

            }
            messageOUT[0] = ' ';
            UART_write(uart, messageOUT, strlen(messageOUT) + 1);
            UART_write(uart, messageOUT, strlen(messageOUT) + 1);

            morseind = 0;

            Task_sleep(3000000 / Clock_tickPeriod);

            programState = READING;

        }
      else if (programState == READING) {

            UART_read(uart, &input, 3);

            if (input != 0) {
                System_printf("character detected!\n");
                System_flush();
                arrived_morsechars[reading_index] = input;
                space_index = 0;
            } else {
                space_index++;
                arrived_morsechars[reading_index] = ' ';
            }
            input = 0;
            reading_index++;

            if (space_index == 3) {
                if ((arrived_morsechars[0] != ' ') || (arrived_morsechars[1] != ' ') || (arrived_morsechars[2] != ' ')) {
                    display_morse_list(arrived_morsechars);
                    decode_morse(arrived_morsechars);

                }

                reading_index = 0;
                space_index = 0;

                clearCharList(arrived_morsechars, strlen(arrived_morsechars));
            }

        Task_sleep(100000 / Clock_tickPeriod);


    }

        Task_sleep(100000 / Clock_tickPeriod);

    }

}

Void sensorFxn(UArg arg0, UArg arg1)
{

    float ax, ay, az, gx, gy, gz;

    I2C_Handle i2cMPU; // Own i2c-interface for MPU9250 sensor
    I2C_Params i2cMPUParams;

    I2C_Params_init(&i2cMPUParams);
    i2cMPUParams.bitRate = I2C_400kHz;
    // Note the different configuration below
    i2cMPUParams.custom = (uintptr_t) &i2cMPUCfg;

    // MPU power on
    PIN_setOutputValue(hMpuPin, Board_MPU_POWER, Board_MPU_POWER_ON);

    // Wait 100ms for the MPU sensor to power up
    Task_sleep(100000 / Clock_tickPeriod);
    System_printf("MPU9250: Power ON\n");
    System_flush();

    // MPU setup and calibration
    System_printf("MPU9250: Setup and calibration...\n");
    System_flush();

    //  mpu9250_setup(&i2cMPU);

    System_printf("MPU9250: Setup and calibration OK\n");
    System_flush();

    // Loop forever
    while (1)
    {
        if (programState == WRITING)
        {

            i2cMPU = I2C_open(Board_I2C0, &i2cMPUParams);
            if (i2cMPU == NULL)
            {
                System_abort("Error Initializing I2CMPU\n");
            }

            mpu9250_setup(&i2cMPU);

            // MPU ask data
            mpu9250_get_data(&i2cMPU, &ax, &ay, &az, &gx, &gy, &gz);

            clearList(values, valuess);
            clearList(maxes, maxess);

            beepedee(1000, 500, 5, 250000, 125000);

            while (1)
            {

                if (removing_morse_char == true)
                {
                    morseind = morseind - 1;
                    beepedee(1500, 0, 3, 250000, 75000);
                    removing_morse_char = false;
                }

                mpu9250_get_data(&i2cMPU, &ax, &ay, &az, &gx, &gy, &gz);
                v = (ax * ax + ay * ay + az * az);
                if (max < v)
                {
                    max = v;
                    addValue(maxes, maxess, max);
                }
                addValue(values, valuess, v);

                count++;

                // Datacheck if count is over the checkinterval value
                // Reset after done

                if (count > checkinterval)
                {
                    if (getAvg(maxes, maxess) > shortlimit)
                    {
                        if (getAvg(maxes, maxess) > longlimit)
                        {
                            if (getAvg(maxes, maxess) > spacelimit)
                            {
                                morses[morseind] = ' ';
                                morseind++;
                                System_printf("___\n");
                                System_flush();
                                playBuzzerAndLed(2000000, 2000);

                            }
                            else
                            {
                                morses[morseind] = '-';
                                morseind++;
                                System_printf("-\n");
                                System_flush();
                                playBuzzerAndLed(1500000, 2000);

                            }

                        }
                        else
                        {
                            morses[morseind] = '.';
                            morseind++;
                            System_printf(".\n");
                            System_flush();
                            playBuzzerAndLed(500000, 2000);

                        }
                        // Successfully detected a morse character
                        // Resets counters and lists
                        count = 0;
                        v = 0;
                        max = 0;
                        clearList(values, valuess);
                        clearList(maxes, maxess);
                        idlecount = 0;

                    }
                    else
                    {
                        // No character detected in this evaluation
                        // Halves the count to avoid checking too often
                        // Incrementing idle counter to timeout after given value.
                        count = 1.0 * count / 2;
                        idlecount++;
                    }

                }

                if (idlecount > idlelimit || programState == MESSAGE_READY
                        || morsess - 2 < morseind)
                {
                    break;
                }

                Task_sleep(20000 / Clock_tickPeriod);
            }

            idlecount = 0;
            beepedee(1000, 500, 5, 250000, 125000);

            sendMessage(morses, morseind);

            // Sleep 100ms
            Task_sleep(100000 / Clock_tickPeriod);
            Task_sleep(100000 / Clock_tickPeriod);

            System_flush();
            I2C_close(i2cMPU);

            Task_sleep(100000 / Clock_tickPeriod);

            programState = MESSAGE_READY;
        }

    }
}

Int main(void)
{

    // Task variables

    Task_Handle uartTaskHandle;
    Task_Params uartTaskParams;
    Task_Handle task;
    Task_Params taskParams;

    // Initialize board
    Board_initGeneral();

    // Include the bus in the program

    Board_initI2C();

    // Inncluding UART

    Board_initUART();

    // Enable the pins for use in the program

    buttonHandle = PIN_open(&buttonState, buttonConfig);
    if (!buttonHandle)
    {
        System_abort("Error initializing button pins\n");
    }
    ledHandle = PIN_open(&ledState, ledConfig);
    if (!ledHandle)
    {
        System_abort("Error initializing LED pins\n");
    }
    if (PIN_registerIntCb(buttonHandle, &buttonFxn) != 0)
    {
        System_abort("Error registering button callback function");
    }

    hMpuPin = PIN_open(&MpuPinState, MpuPinConfig);
    if (hMpuPin == NULL)
    {
        System_abort("Pin open failed!");
    }

    button2Handle = PIN_open(&button2State, button2Config);
    if (!button2Handle)
    {
        System_abort("Error initializing button pin\n");
    }

    if (PIN_registerIntCb(button2Handle, &button2Fxn) != 0)
    {
        System_abort("Error registering button callback function");
    }

    // Buzzer pin

    hBuzzer = PIN_open(&sBuzzer, cBuzzer);
    if (hBuzzer == NULL)
    {
        System_abort("Pin open failed!");
    }

    Task_Params_init(&uartTaskParams);
    uartTaskParams.stackSize = STACKSIZE;
    uartTaskParams.stack = &uartTaskStack;
    uartTaskParams.priority = 2;
    uartTaskHandle = Task_create(uartTaskFxn, &uartTaskParams, NULL);
    if (uartTaskHandle == NULL)
    {
        System_abort("Task create failed!");
    }

    Task_Params_init(&taskParams);
    taskParams.stackSize = STACKSIZE;
    taskParams.stack = &taskStack;
    task = Task_create((Task_FuncPtr) sensorFxn, &taskParams, NULL);
    if (task == NULL)
    {
        System_abort("Task create failed!");
    }

    /* Sanity check */
    System_printf("Hello world!\n");
    System_flush();

    /* Start BIOS */
    BIOS_start();

    return (0);
}

// Clearing list by replacing with zeros

void clearList(float *list, uint8_t listsize)
{
    uint8_t i;
    for (i = 0; i < listsize; i++)
    {
        list[i] = 0;
    }
}

// Clearing charlist by replacing with zeros

void clearCharList(char *list, uint8_t listsize)
{
    uint8_t i;
    for (i = 0; i < listsize; i++)
    {
        list[i] = 0;
    }
}

// Calculating average of given list of numbers

float getAvg(float *list, uint8_t listsize)
{
    uint8_t i;
    float sum = 0;
    for (i = 0; i < listsize; i++)
    {
        sum = sum + list[i];
    }
    return (1.0 * sum / listsize);
}

// Adding value to the list by shifting previous values backwards

void addValue(float *list, uint8_t listsize, float value)
{

    uint8_t i;
    for (i = 1; i < listsize; i++)
    {
        list[i - 1] = list[i];
    }
    list[listsize - 1] = value;
}

// Playing buzzer and blinking led

void beepedee(int startingfreq, int freqchange, uint8_t beepcount, int beeplength,
             int breaklength)
{
    int freq = startingfreq;
    uint8_t i;
    uint_t pinValue = PIN_getOutputValue(Board_LED0);
    if (silencemode == false)
    {
        for (i = 0; i < beepcount; i++)
        {
            buzzerOpen(hBuzzer);
            pinValue = 1;
            PIN_setOutputValue(ledHandle, Board_LED0, pinValue);
            buzzerSetFrequency(freq);
            Task_sleep(beeplength / Clock_tickPeriod);
            freq = freq + freqchange;
            pinValue = 0;
            PIN_setOutputValue(ledHandle, Board_LED0, pinValue);
            buzzerClose();
            Task_sleep(breaklength / Clock_tickPeriod);
        }
    }
    else
    {
        for (i = 0; i < beepcount; i++)
        {
            pinValue = 1;
            PIN_setOutputValue(ledHandle, Board_LED0, pinValue);

            Task_sleep(beeplength / Clock_tickPeriod);

            pinValue = 0;
            PIN_setOutputValue(ledHandle, Board_LED0, pinValue);

            Task_sleep(breaklength / Clock_tickPeriod);
        }
    }

}

// Fuction for playing buzzer and led

void playBuzzerAndLed(int time, int freq)
{

    uint_t pinValue = PIN_getOutputValue(Board_LED0);
    if (silencemode == false)
    {

        pinValue = 1;
        PIN_setOutputValue(ledHandle, Board_LED0, pinValue);
        buzzerOpen(hBuzzer);
        buzzerSetFrequency(freq);

        Task_sleep(time / Clock_tickPeriod); // Led and buzzer open for xx ms

        //led and buzzer off
        pinValue = 0;
        PIN_setOutputValue(ledHandle, Board_LED0, pinValue);
        buzzerClose();

    }
    else
    {

        pinValue = 1;
        PIN_setOutputValue(ledHandle, Board_LED0, pinValue);

        Task_sleep(time / Clock_tickPeriod);

        pinValue = 0;
        PIN_setOutputValue(ledHandle, Board_LED0, pinValue);

    }

}
//Function for going through the char list and sending each morse char of the list, !!modify //call to work with uart!! - DEBUG

void sendMessage(char *list, int endpoint)
{
    uint8_t i;
    for (i = 0; i < endpoint; i++)
    {
        System_printf("%c ", list[i]);
        System_flush();
    }
}

// Finds the letter for the given morse code from the struct

char morse_to_letter(char *morse, MorseCode *morse_table)
{
    uint8_t size = 26; // Number of letters
    uint8_t i;
    for (i = 0; i < size; i++)
    {
        if (strcmp(morse_table[i].morse, morse) == 0)
        {
            return morse_table[i].letter;
        }
    }
    char error = '?';
    return error; // If letter was not found
}

// Function for decoding morse to letters

void decode_morse(char arrived_morsechars[])
{
    uint8_t length = strlen(arrived_morsechars);
    char letter;
    uint8_t j = 0;
    uint8_t i;

    while (arrived_morsechars[0] == ' ')
    {
        int i;
        for (i = 0; i < length; i++)
        {
            arrived_morsechars[i] = arrived_morsechars[i + 1];
        }
    }

    for (i = 0; i < length; i++)
    {
        if (arrived_morsechars[i] != ' ')
        {

            letter_morselist[j] = arrived_morsechars[i];
            j++;
        }
        else
        {
            if ((arrived_morsechars[i - 1] != ' ') && (i != 0))
            {

                letter = morse_to_letter(letter_morselist, morse_table);

                char print[16];
                sprintf(print, "%c\n", letter);
                System_printf(print);
                System_flush();
                j = 0;
                clearCharList(letter_morselist, strlen(letter_morselist));

            }
        }
    }

}

//Fuction for showing morse code with buzzer and led

void display_morse_list(char arrived_morsechars[])
{
    char dit = '.';
    char dah = '-';
    uint8_t i;
    uint8_t length = strlen(arrived_morsechars);


    for (i = 0; i < reading_index; i++) {
        char character = arrived_morsechars[i];
        System_printf("%c\n", arrived_morsechars[i]);
        System_flush();
        if (character == dit)
        {

            playBuzzerAndLed(500000, 2000);

        }
        else if (character == dah)
        {

            playBuzzerAndLed(1500000, 2000);

        }

        Task_sleep(100000 / Clock_tickPeriod);

    }

}


