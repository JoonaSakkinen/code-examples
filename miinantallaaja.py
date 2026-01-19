""""
Tämän moduulin nimi on miinantallaaja, moduuli käyttää moduuleja pyglet
ja haravasto.

Tässä moduulissa on muutama yleishyödyllinen funktio:
- onrajoissa(x, y, xraja, yraja)
    Tämä funktio ottaa parametreina kaksi arvoa joita tutkitaan, x ja y.
    Lisäksi se ottaa parametreina ylärajat molemmille niistä, xraja ja yraja.
    Funktio tutkii ovatko sekä x, että y korkeintaan niiden ylärajojen
    suuruisia ja vähintään 0. Funktio palauttaa totuusarvon True, jos arvot
    ovat rajojen sisällä, ja False, jos ne eivät ole.

- pyyda_luku(merkkijono, virheviesti, alaraja, ylaraja)
    Tämä funktio ottaa parametreina merkkijonon, virheviestin, alarajan
    ja ylärajan. Se tulostaa merkkijonon, jolla se kysyy arvoa.
    Jos käyttäjän antama arvo ei ole rajojen sisällä, se palauttaa
    virheviestin ja kysyy niin kauan arvoa uudestaan, kunnes annettu arvo on
    rajojen sisällä oleva numero ja palauttaa sitten annetun hyväksytyn arvon.

- nayton_resoluution_maaritys()
    Tämä funktio selvittää pyglet moduulin avulla näytön resoluution.
    Funktio palauttaa leveyden ja korkeuden, jotka voidaan tallettaa
    haluttuihin muuttujiin.

Kyseessä on Miinantallaaja peli, jossa pelaajalla on tehtävänään
avata kaikki tyhjät ruudut voittaakseen pelin. Jos pelaaja avaa ruudun, jonka
sisällä on miina "x", hän häviää pelin. Pelaaja avaa ruutuja hiiren vasemmalla
painikkeella, hän voi myös merkitä ruutuihin huutomerkkejä päälle ja pois
klikkaamalla ruutuun hiiren oikealla painikkeella. Tarkempi pelin kulku
selviää pelaajalle kokeilemalla. Alkuvalikossa on 4 toimintoa,
jotka ovat selitetty auki ohjelman sisällä.

Onnea peliin!
"""
import os
import random
from datetime import datetime

import pyglet
import haravasto


tila = {
    "kentta": [],
    "flags": [],
    "max_leveys": 0,
    "leveys": 2,
    "max_korkeus": 0,
    "korkeus": 2,
    "miinoja": 1,
    "avatutruudut": 0,
    "suorituskesken": True,
    "pelipaalla": True,
    "aloitusaika": None,
    "pelinkesto": 0,
    "kaytetyt_vuorot": 0,
    "pelaajan_nimi": "Anonymous",
    "tulos": ""
}


def lue_tilastot_tiedostosta(tnimi):
    """
    Lukee aiempien pelikertojen tilastot tiedostosta.
    """
    print("Miinantallaaja pelitilastot: ")
    try:
        with open(tnimi, encoding="utf-8") as lahde:
            for rivi in lahde.readlines():
                pvmaika, pelaaja, tulos, vuorot, kaika, kenttak, miinat = rivi.split(",")
                output = (f"Ajankohta: {pvmaika} - Pelaaja: {pelaaja}" +
                          f" - Tulos: {tulos} - Käytetyt vuorot: {vuorot}" +
                          f" - Pelin kesto: "
                          f"{int(kaika) // 60}m {int(kaika) % 60}s - "
                          f"Kentän koko: {kenttak}" +
                          f" - Miinojen lukumäärä: {miinat}")
                print(output)
    except IOError:
        print("Kohdetiedostoa ei voitu avata. Tilastojen luku epäonnistui.")


def tallenna_peli_tiedostoon(tnimi):
    """
    Tallentaa juuri päättyneen pelin tiedostoon tilastoihin.
    """
    try:
        with open(tnimi, "a", encoding="utf-8") as kohde:
            kohde.write(
                f"{datetime.now().replace(microsecond=0)},"
                f"{tila["pelaajan_nimi"]},{tila["tulos"]}," +
                f"{tila["kaytetyt_vuorot"]},{tila["pelinkesto"]}," +
                f"{tila["leveys"]}x{tila["korkeus"]},{tila["miinoja"]}\n"
            )
    except IOError:
        print("Kohdetiedostoa ei voitu avata. Tilaston tallennus epäonnistui")


def miinoita(kentta, ruutulista, miinaluku):
    """
    Asettaa kentälle N kpl miinoja satunnaisiin paikkoihin.
    """
    randruutu = random.randint(0, (len(ruutulista) - 1))

    while miinaluku > 0:
        kentta[ruutulista[randruutu][1]][ruutulista[randruutu][0]] = "x"
        ruutulista.remove(ruutulista[randruutu])
        miinaluku -= 1
        if miinaluku > 0:
            randruutu = random.randint(0, (len(ruutulista) - 1))


def onrajoissa(x, y, xraja, yraja):
    """
    Tarkistaa onko koordinaatti pelikentän rajojen sisällä.
    """
    if x < 0:
        return False
    if y < 0:
        return False
    if x > xraja:
        return False
    if y > yraja:
        return False
    return True


def miinatviereisissa(ruudukko, tx, ty):
    """
    Laskee ruudukosta ruudun ympärillä olevat miinat
    ja palauttaa niiden summan.
    """
    maxx = len(ruudukko[0]) - 1
    maxy = len(ruudukko) - 1

    miinaluku = 0

    for y in range(ty - 1, ty + 2, 1):
        for x in range(tx - 1, tx + 2, 1):
            if onrajoissa(x, y, maxx, maxy):
                if ruudukko[y][x] == "x":
                    miinaluku += 1
    return miinaluku


def ruuduntulvaus(ruudukko, x, y):
    """
    Avaa annetusta x, y -ruudusta lähtien kaikki tyhjät viereiset ruudukon
    rajojen sisäll olevat ruudut ja merkitsee tyhjää aluetta rajaaviin
    ruutuihin miinojen lukumäärän niiden ympäristöstä,
    lähimmästä kahdeksasta ruudusta.
    """

    tulva = [(x, y)]

    maxx = len(ruudukko[0]) - 1
    maxy = len(ruudukko) - 1

    while len(tulva) > 0:
        tx = tulva[-1][0]
        ty = tulva[-1][1]
        tulva.pop()
        if miinatviereisissa(ruudukko, tx, ty) == 0 and ruudukko[ty][
            tx] == " ":

            for ly in range(ty - 1, ty + 2, 1):
                for lx in range(tx - 1, tx + 2, 1):
                    if onrajoissa(lx, ly, maxx, maxy) and ruudukko[ly][lx] == " ":
                        miinaluku = miinatviereisissa(ruudukko, lx, ly)
                        if miinaluku == 0:
                            tulva.append((lx, ly))
                        else:
                            tila["kentta"][ly][lx] = str(miinaluku)
                            tila["avatutruudut"] += 1
            tila["kentta"][ty][tx] = "0"
            tila["avatutruudut"] += 1


def ruudun_avaus(ruudukko, x, y):
    """
    Avaa annetusta x, y -koordinaatista ruudun.
    """
    tila["kaytetyt_vuorot"] += 1
    miinaluku = miinatviereisissa(ruudukko, x, y)
    if miinaluku > 0 and tila["kentta"][y][x] == " ":
        tila["kentta"][y][x] = str(miinaluku)
        tila["avatutruudut"] += 1
    elif tila["kentta"][y][x] != "x":
        ruuduntulvaus(ruudukko, x, y)
    voitto_havio_tarkistus(ruudukko, x, y)


def voitto_havio_tarkistus(ruudukko, x, y):
    """
    Tarkistaa johtaako ruudun avaus häviöön tai voittoon.
    Eli osuuko avaus miinaan tai avataanko viimeinen miinaton ruutu.
    Jos peli päättyy, suoritetaan paata_peli()
    """
    if ruudukko[y][x] == "x":
        print("Häviö!")
        tila["tulos"] = "Häviö"
    elif tila["avatutruudut"] + tila["miinoja"] == tila["leveys"] * tila[
        "korkeus"]:
        print("Voitto!")
        tila["tulos"] = "Voitto"
    else:
        return
    paata_peli()


def paata_peli():
    """
    Suorittaa pelin päättämiseen liittyvät toimenpiteet.
    """
    tila["suorituskesken"] = False
    tila["pelinkesto"] = int(
        (datetime.now() - tila["aloitusaika"]).total_seconds())
    tallenna_peli_tiedostoon("tilastot.csv")


def piirra_kentta():
    """
    Käsittelijäfunktio, joka piirtää kaksiulotteisena listana kuvatun
    miinakentän ruudut näkyviin peli-ikkunaan. Funktiota kutsutaan aina kun
    pelimoottori pyytää ruudun näkymän päivitystä. Lopuksi lisätään
    mahdolliset liput joita pelaaja on halunnut käyttää miinojen merkkaamiseen.
    Lipuilla ei haluta sekoittaa miinakentän toimintaa,
    joten ne pidetään erillisellä listalla.
    """

    haravasto.tyhjaa_ikkuna()
    haravasto.piirra_tausta()

    xlen = len(tila["kentta"][0])
    ylen = len(tila["kentta"])

    for x in range(xlen):
        for y in range(ylen):
            if tila["kentta"][y][x] == "x":
                if tila["suorituskesken"]:
                    haravasto.lisaa_piirrettava_ruutu(" ", x * 40,
                                                      y * 40)
                else:
                    haravasto.lisaa_piirrettava_ruutu("x", x * 40,
                                                      y * 40)
            else:
                haravasto.lisaa_piirrettava_ruutu(tila["kentta"][y][x], x * 40,
                                                  y * 40)
    for (x, y) in tila["flags"]:
        if tila["suorituskesken"]:
            haravasto.lisaa_piirrettava_ruutu("f", x * 40, y * 40)
        elif tila["kentta"][y][x] != "x":
            haravasto.lisaa_piirrettava_ruutu("f", x * 40, y * 40)

    haravasto.piirra_ruudut()


def kasittele_hiiri(x, y, nappi, muokkausnapit):
    """
    Tätä funktiota kutsutaan kun käyttäjä klikkaa sovellusikkunaa hiirellä.
    Funktio avaa ruudun, joka vastaa koordinaatteja,
    tai suorittaa lopetuksen, mikäli peli on päättynyt.
    """
    if tila["suorituskesken"]:
        if nappi == 1:
            xr = x // 40
            yr = y // 40
            ruudun_avaus(tila["kentta"], xr, yr)

        elif nappi == 4:
            xr = x // 40
            yr = y // 40
            if (xr, yr) in tila["flags"]:
                tila["flags"].remove((xr, yr))
            else:
                tila["flags"].append((xr, yr))

        elif nappi == 2:
            print(f"Hiiren nappia keski painettiin kohdassa {x}, {y}")
    else:
        haravasto.lopeta()


def valikko():
    """
    Kysyy käyttäjältä kirjainta eri annetuista vaihtoehdoista.
    Avaa kirjainta vastaavan toiminnon.
    """
    print("Miinantallaaja:")
    print("(A)loita uusi peli")
    print("(T)ilastot")
    print("(P)poistaa tilastot")
    print("(Q)uittaa")
    while True:
        valinta = input("Tee valintasi - A/T/P/Q: ").strip().lower()

        if valinta == "a":
            pelin_aloitus()
        elif valinta == "t":
            lue_tilastot_tiedostosta("tilastot.csv")
        elif valinta == "p":
            try:
                os.remove("tilastot.csv")
            except OSError:
                pass
        elif valinta == "q":
            break
        else:
            print("Valitsemaasi toimintoa ei ole olemassa")


def pyyda_luku(merkkijono, virheviesti, alaraja, ylaraja):
    """
    Kysyy käyttäjältä kokonaislukua käyttäen kysymyksenä parametrina annettua
    merkkijonoa. Virheellisen syötteen kohdalla käyttäjälle näytetään toisena
    parametrina annettu virheilmoitus. Käyttäjän antama kelvollinen syöte
    palautetaan kokonaislukuna. Luvun täytyy olla parametreina annettujen ala-
    ja ylärajan välissä.
    """

    while True:
        try:
            annettu_luku = int(input(merkkijono))
            if alaraja <= annettu_luku <= ylaraja:
                break
            print(virheviesti)
        except ValueError:
            print(virheviesti)
    return annettu_luku


def nayton_resoluution_maaritys():
    """
    Testataan sen näytön resoluutio, johon peli-ikkuna on avautumassa.
    Näin voimme kätevästi määrittää maksimiarvot ruudukon leveydelle
    ja korkeudelle.
    """
    testi_ikkuna = pyglet.window.Window(fullscreen=True)
    leveys = testi_ikkuna.width // 40
    korkeus = testi_ikkuna.height // 40 - 2
    testi_ikkuna.close()

    return leveys, korkeus


def kentan_maaritys():
    """
    Määritetään kentän parametrit kysyttyjen arvojen mukaan.
    """
    tila["pelaajan_nimi"] = ((input("Anna pelaajan nimi: "))
                             .replace(",", ""))
    tila["leveys"] = pyyda_luku(
        f"Anna kentän leveys (3 - {tila["max_leveys"]}): ",
        "Virheellinen leveys!", 3,
        tila["max_leveys"])
    tila["korkeus"] = pyyda_luku(
        f"Anna kentän korkeus (3 - {tila["max_korkeus"]}): ",
        "Virheellinen korkeus!", 3,
        tila["max_korkeus"])
    max_miinat = tila["leveys"] * tila["korkeus"] - 1
    tila["miinoja"] = pyyda_luku(
        f"Anna miinojen lukumäärä (1 - {max_miinat}): ",
        "Virheellinen miinojen määrä!", 1,
        max_miinat)


def muuttujien_nollaus():
    """
    Muuttujien alustus/nollaus uutta peliä varten
    """
    tila["flags"].clear()
    tila["suorituskesken"] = True
    tila["avatutruudut"] = 0
    tila["kaytetyt_vuorot"] = 0


def pelin_aloitus():
    """
    Lataa pelin tiedot, grafiikat,
    luo peli-ikkunan ja asettaa siihen piirtokäsittelijän.
    Aloitusaika määritetään prosessointien jälkeen
    periaatteellisista syistä,
    voi vähentää epäreilua viivettä hitaammilla laitteilla.
    """
    muuttujien_nollaus()
    kentan_maaritys()

    kentta = []
    jaljella = []
    for y in range(tila["korkeus"]):
        kentta.append([])
        for x in range(tila["leveys"]):
            kentta[-1].append(" ")
            jaljella.append((x, y))

    tila["kentta"] = kentta

    miinoita(tila["kentta"], jaljella, tila["miinoja"])
    haravasto.lataa_kuvat("spritet")
    haravasto.luo_ikkuna((tila["leveys"] * 40), (tila["korkeus"] * 40))
    haravasto.aseta_piirto_kasittelija(piirra_kentta)
    haravasto.aseta_hiiri_kasittelija(kasittele_hiiri)

    tila["aloitusaika"] = datetime.now()
    haravasto.aloita()


def main():
    """
    Ohjelman alkaa täältä. Ensin keräämme tiedot käytetyn näytön resoluutiosta.
    Sitten siirrymme valikkosilmukkaan, jossa kierrämme kunnes ohjelma
    lopetetaan valitsemalla "Q".
    """
    tila["max_leveys"], tila["max_korkeus"] = nayton_resoluution_maaritys()
    valikko()


if __name__ == "__main__":
    main()
