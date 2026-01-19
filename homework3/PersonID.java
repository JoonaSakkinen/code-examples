
package com.mycompany.homework3;

public class PersonID {

    private String birthDate;

    public PersonID() {
        this.birthDate = ConstantValues.NO_BIRTHDATE;
    }

    public String getBirthDate() {
        return this.birthDate;
    }

    public String setPersonID(final String personID) {
        if (checkPersonIDNumber(personID)) {
            String birthDateV = personIDToDate(personID);
            boolean isBirthDay = checkBirthdate(birthDateV);
            boolean isValidChar = checkValidCharacter(personID);
            if (isBirthDay) {
                if (isValidChar) {
                    this.birthDate = birthDateV;
                    return "Ok";
                } else {
                    return ConstantValues.INCORRECT_CHECKMARK;
                }
            } else {
                return ConstantValues.INVALID_BIRTHDAY;
            }
        } else {
            return ConstantValues.INVALID_BIRTHDAY;
        }
    }

    private String personIDToDate(String personId) {
        char letters[] = personId.toCharArray();
        String date = personId.substring(0, 2);
        String month = personId.substring(2, 4);
        String year = personId.substring(4, 6);

        char eighteen = 43;
        char nineteen = 45;
        char twenieth = 65;

        String preNumbers = "";

        if (letters[6] == eighteen) {
            preNumbers = "18";
        }

        if (letters[6] == nineteen) {
            preNumbers = "19";
        }

        if (letters[6] == twenieth) {
            preNumbers = "20";
        }

        return date + "." + month + "." + preNumbers + year;
    }

    private boolean checkPersonIDNumber(final String personId) {
        if (personId == null || personId.length() != 11) {
            return false;
        }
        char centuryChar = personId.charAt(6);
        return centuryChar == '+' || centuryChar == '-' || centuryChar == 'A';
    }

    private boolean checkLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    private boolean checkValidCharacter(final String personId) {
        if (personId == null || personId.length() != 11) {
            return false;
        }
        String numericPart = personId.substring(0, 6) + personId.substring(7, 10);
        try {
            long number = Long.parseLong(numericPart);
            int remainder = (int) (number % 31);

            char expectedControlChar;
            if (remainder >= 0 && remainder <= 9) {
                expectedControlChar = (char) ('0' + remainder);
            } else {
                char[] controlChars = {
                    'A', 'B', 'C', 'D', 'E', 'F', 'H', 'J', 'K', 'L', 'M',
                    'N', 'P', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y'
                };
                expectedControlChar = controlChars[remainder - 10];
            }

            char actualControlChar = personId.charAt(10);
            return expectedControlChar == actualControlChar;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean checkBirthdate(final String date) {
        try {
            String[] parts = date.split("\\.");
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);

            if (month < 1 || month > 12 || day < 1) {
                return false;
            }

            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            if (month == 2 && checkLeapYear(year)) {
                daysInMonth[1] = 29;
            }

            return day <= daysInMonth[month - 1];
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return false;
        }
    }
}
