# Migratie Raspberry Pi 4 van microSD naar SATA-SSD (via SSH)

## Overzicht van de setup

- **Hardware:** Raspberry Pi 4
- **Oude opslag:** 64 GB microSD-kaart (`/dev/mmcblk0`, bewaard als reservekopie)
- **Nieuwe opslag:** Samsung 870 EVO 250 GB (`/dev/sda`)
- **Adapter:** StarTech USB 3.0-naar-2,5" SATA-kabel (aangesloten op blauwe USB 3.0-poort)
- **Besturingssysteem:** Raspberry Pi OS Bookworm 64-bit (`Linux pi 6.12.47+rpt-rpi-v8 #1 SMP PREEMPT Debian 1:6.12.47-1+rpt1~bookworm (2025-09-16) aarch64 GNU/Linux`)
- **Actieve services:** Docker Compose met `postgres`, `grafana` en `prometheus`
- **Werkwijze:** Volledig headless via SSH

## 1. SSD aansluiten, systeem bijwerken en schijfnaam controleren

1. Sluit de Samsung 870 EVO 250 GB aan op de StarTech USB 3.0-naar-SATA-kabel en steek deze in een **blauwe USB 3.0-poort** van de Raspberry Pi 4. Laat overige USB-opslag tijdelijk los.
2. Werk Bookworm en de EEPROM-bootloader bij via SSH en herstart:

```bash
sudo apt update && sudo apt full-upgrade -y
sudo rpi-eeprom-update -a
sudo reboot
```

3. Controleer na het herstarten de schijfnamen:

```bash
lsblk
```

- `mmcblk0`: 64 GB microSD-kaart
- `sda`: Samsung 870 EVO 250 GB (`sda1` = bootpartitie op `/boot/firmware`, `sda2` = root-partitie op `/`)

## 2. Docker Compose stoppen en klonen met `rpi-clone`

1. Installeer de Bookworm-geschikte fork van `rpi-clone` (`geerlingguy/rpi-clone`), die `/boot/firmware` ondersteunt, nieuwe `PARTUUID`-waarden instelt en de root-partitie automatisch vergroot:

```bash
curl https://raw.githubusercontent.com/geerlingguy/rpi-clone/master/install | sudo bash
```

2a. Stop home-monitor (het java proces)
```bash
cd ~
./repository/repository-run-scripts/stop.sh home-monitor
ps axu | grep java
```
Home-monitor heeft even nodig om te stoppen. Herhaal de ps -axu, een aantal keer, totdat je de lange regel met het runnen van home-monitor niet meer ziet.

2b. Stop de Docker Compose-stack netjes met `stop` (niet `down`), zodat `postgres`, `grafana` en `prometheus` tijdens het klonen geen bestanden meer wegschrijven:

```bash
cd /pad/naar/jouw/docker-compose-map
docker compose stop
docker compose ps
```

Controleer dat alle drie de containers op `Exited` staan.

3. Start de kloon naar `/dev/sda`:

```bash
sudo rpi-clone -f sda
```

4. Bevestig de prompts in de terminal:
   - `Initialize destination disk`: typ `yes`
   - `Optional destination ext4 fs volume label`: druk op **Enter**
   - Unmounten van `/dev/sda` zodra het kopiëren klaar is: druk op **Enter**

*Opmerking:* Bij ca. 10 GB gebruikte data blijft `rpi-clone` enige tijd (doorgaans 5–15 minuten) staan op `Syncing file systems (can take a long time)`. Voortgang is desgewenst vanuit een tweede SSH-sessie te volgen met `watch -n 5 df -h /mnt/clone`.

## 3. Bootvolgorde instellen

1. Open `raspi-config` (opgeslagen in de EEPROM van de Raspberry Pi 4):

```bash
sudo raspi-config
```

2. Kies **6 Advanced Options → Boot Order** (`A4` of `A6`) en selecteer **`B2` USB Boot** (`BOOT_ORDER=0xf14`: eerst USB, daarna microSD).
3. Kies **Finish**, maar kies **No** bij de vraag om direct te herstarten.

## 4. Overschakelen naar de SSD en controleren

1. Sluit de Raspberry Pi netjes af:

```bash
sudo poweroff
```

2. Wacht tot het groene lampje stopt met knipperen, verwijder de 64 GB microSD-kaart, laat de SSD in de blauwe USB 3.0-poort zitten en start de Pi opnieuw op.
3. Controleer via SSH dat de Pi vanaf de SSD draait:

```bash
lsblk
df -h
```

Behaalde uitvoer:

```text
Filesystem      Size  Used Avail Use% Mounted on
udev            1.6G     0  1.6G   0% /dev
tmpfs           760M  1.6M  758M   1% /run
/dev/sda2       228G   11G  206G   5% /
tmpfs           1.9G  212K  1.9G   1% /dev/shm
tmpfs           5.0M   16K  5.0M   1% /run/lock
/dev/sda1       511M   80M  432M  16% /boot/firmware
tmpfs           380M   44K  380M   1% /run/user/1000
```

4a. Start de Docker Compose-stack weer op vanaf de SSD:

```bash
cd /pad/naar/jouw/docker-compose-map
docker compose start
docker compose ps
```

4b. Start home-monitor weer op

```bash
cd ~
/home/martinschijf/repository/repository-run-scripts/run.sh ms home-monitor
tail -f application/home-monitor/log
```
Check met tail hoe de voortgang van de log is. Als je iets als "Started HomeMonitorApplicationKt in 41.516 seconds (process running for 44.285)" ziet, dan is home-monitor opgestart. Met control-c kan je het afbreken.

Bewaar de oude 64 GB microSD-kaart als noodkopie: dankzij `BOOT_ORDER=0xf14` start de Pi daar automatisch van op als de SSD ooit losraakt.

## 5. TRIM (`UNMAP`) en wekelijkse `fstrim.timer` instellen

Omdat Linux bij het verwijderen van bestanden alleen zijn eigen inhoudsopgave bijwerkt, geeft `fstrim` via USB/SCSI (`UNMAP`) aan de Samsung 870 EVO door welke blokken vrij zijn. Dat voorkomt onnodige *write amplification* en houdt schrijfsnelheden (o.a. voor Postgres en Prometheus) stabiel.

1. Zoek de vendor- en product-ID van de StarTech USB-adapter op met `lsusb` (bijvoorbeeld `174c:55aa`) en maak een blijvende udev-regel aan:

```bash
sudo nano /etc/udev/rules.d/10-trim.rules
```

Inhoud (met de ID's uit `lsusb`):

```text
ACTION=="add|change", ATTRS{idVendor}=="174c", ATTRS{idProduct}=="55aa", SUBSYSTEM=="scsi_disk", ATTR{provisioning_mode}="unmap"
```

2. Herlaad de udev-regels en controleer de discard-waardes:

```bash
sudo udevadm control --reload-rules && sudo udevadm trigger
lsblk --discard /dev/sda
```

Behaalde uitvoer:

```text
NAME   DISC-ALN DISC-GRAN DISC-MAX DISC-ZERO
sda           0      512B       4G         0
├─sda1        0      512B       4G         0
└─sda2        0      512B       4G         0
```

3. Schakel de wekelijkse `fstrim.timer` in en test eenmalig handmatig:

```bash
sudo systemctl enable --now fstrim.timer
systemctl status fstrim.timer
sudo fstrim -av
```

Behaalde uitvoer:

```text
/boot/firmware: 431.5 MiB (452481024 bytes) trimmed on /dev/sda1
/: 79.1 MiB (82976768 bytes) trimmed on /dev/sda2
```

## Optionele tips voor later

- **Snellere boot zonder SD-kaart:** Als de Pi bij opstarten blijft wachten op het lege microSD-slot, voeg dan onder `[all]` in `/boot/firmware/config.txt` de regel `dtparam=sd_poll_once` toe.
- **USB/UAS-troubleshooting:** Mocht de USB-adapter ooit onstabiel worden in UAS-modus, zet dan vooraan de ene regel in `/boot/firmware/cmdline.txt` de parameter `usb-storage.quirks=XXXX:YYYY:u ` (met de vendor- en product-ID uit `lsusb`).
