# Blox Fruits (Fabric 1.21)

Paket: com.nexusai.blox_fruits  |  Giris noktasi: com.nexusai.blox_fruits.BloxFruitsMod

## Derleme
1. JDK 21 kur.
2. Bu klasorde: `gradle wrapper --gradle-version 8.8` (bir kere), sonra `./gradlew build` (Windows: `gradlew.bat build`)
3. Jar: build/libs/Blox Fruits.jar (ayrica out/Blox Fruits.jar). `-sources.jar` olanini KULLANMA. Kisayol: build.bat (Windows) / build.sh
4. Jar'i .minecraft/mods veya Modrinth profilinin mods klasorune at. Fabric API gerekli.

## Komutlar (OP / seviye 2)
- /froll [oyuncular] [adet]   -> Fruit Roll verir
- /luck [0-999] [oyuncular]   -> sans ayarlar; /luck tek basina mevcut sansi gosterir
- /fruits                     -> herkes, meyve seviyelerini gorur

## Oynanis
- Fruit Roll'a sag tikla -> sansa gore meyve cikar.
- Meyveye sag tik = guc, Shift+sag tik = skill degistir. Kullandikca / vurdukca XP, seviye 700'e kadar.
- Skill 2: Lv.15, Skill 3: Lv.50.
