# Installatie vanaf scratch op SSD

Laatste update: 2027-01-02

De Raspberry Pi 4 draait sinds 2026-12-29 op een SSD (een Samsung 870 EVO 250 GB, aangesloten via een StarTech USB 3.0-naar-2,5" SATA-kabel op een blauwe USB 3.0-poort).

Hieronder volgt de installatie vanaf scratch wanneer dat nodig mocht zijn.

## Inhoudsopgave

- [START (FLASH to SSD)](#start-flash-to-ssd)
- [TIME](#time)
- [change config settings (for instance WIFI)](#change-config-settings-for-instance-wifi)
- [SSH](#ssh)
- [VI (for raspberry pi os)](#vi-for-raspberry-pi-os)
- [JAVA](#java)
- [DOCKER](#docker)
- [DOCKER-COMPOSE](#docker-compose)
- [POSTGRES](#postgres)
- [HOME-MONITOR](#home-monitor)
- [INSTALL REPOSITORY UPDATE SCRIPTS](#install-repository-update-scripts)
- [TIME FOR A RESTART](#time-for-a-restart)
- [BASHRC](#bashrc)
- [DROPBOX SCRIPT](#dropbox-script)
- [BACKUP SCRIPTS](#backup-scripts)
- [CRONTAB](#crontab)
- [TINYTUYA (PYTHON)](#tinytuya-python)
- [INSTALL OOKLA'S SPEEDTEST.CLI](#install-ooklas-speedtestcli)
- [ONDERHOUD & SUPPORT (OS en JAVA 21)](#onderhoud--support-os-en-java-21)
- [IGNORE (NIET_MEER_NODIG)](#ignore-niet-meer-nodig)

  
## START (FLASH to SSD)

* Flash Raspberry Pi OS (Lite of Desktop) met **Raspberry Pi Imager** rechtstreeks naar de **Samsung 870 EVO SSD** (aangesloten op je laptop/pc via de StarTech USB-naar-SATA-kabel).
  * Stel in Raspberry Pi Imager vooraf SSH, wifi, gebruikersnaam en hostnaam `pi` in.
  * Controleer eventueel eenmalig (met een tijdelijke microSD-kaart als de Pi nog niet eerder op USB-boot stond) dat de EEPROM-bootloader op USB-boot staat via `sudo rpi-eeprom-update -a` en `sudo raspi-config` → **6 Advanced Options → Boot Order → B2 USB Boot** (`BOOT_ORDER=0xf14`).
  * Laat het microSD-slot leeg, sluit de SSD aan op een **blauwe USB 3.0-poort** van de Raspberry Pi 4 en start de Pi op.
* Vind het IP-adres (werkt via monitor en keyboard):
  ```bash
  hostname -I
  ```
* Controleer de hostnaam:
  ```bash
  hostname
  ```
  Zorg ervoor dat de naam `pi` is (zodat de Pi met `pi.local` te benaderen is via de browser).
* Controleer of de Pi echt vanaf de SSD draait (`/` op `/dev/sda2` en `/boot/firmware` op `/dev/sda1`):
  ```bash
  lsblk
  df -h /
  ```
* SSH werkt nu al; onderstaande stappen kunnen ook nog via keyboard + monitor:
  ```bash
  sudo apt update
  sudo apt upgrade
  ```
* Zet TRIM (`UNMAP`) en de wekelijkse `fstrim.timer` aan voor de Samsung 870 EVO:
  ```bash
  lsusb
  sudo nano /etc/udev/rules.d/10-trim.rules
  ```
  Voeg deze regel toe (pas `idVendor` en `idProduct` zo nodig aan op basis van `lsusb`):
  ```text
  ACTION=="add|change", ATTRS{idVendor}=="174c", ATTRS{idProduct}=="55aa", SUBSYSTEM=="scsi_disk", ATTR{provisioning_mode}="unmap"
  ```
  Herlaad de udev-regels, controleer `lsblk --discard /dev/sda` (`512B` / `4G`) en activeer `fstrim.timer`:
  ```bash
  sudo udevadm control --reload-rules && sudo udevadm trigger
  lsblk --discard /dev/sda
  sudo systemctl enable --now fstrim.timer
  sudo fstrim -av
  ```

## TIME

Controleer de tijd (op Ubuntu kan deze verkeerd staan):

```bash
date
```

Als de tijd niet klopt, pas deze aan zoals beschreven op [DigitalOcean – time synchronization](https://digitalocean.com):

```bash
sudo timedatectl set-timezone Europe/Amsterdam
sudo timedatectl set-ntp no
sudo apt install ntp
```

## change config settings (for instance WIFI)

Met onderstaand commando kun je bepaalde instellingen wijzigen, bijvoorbeeld de wifi-instellingen (SSID, wifi-wachtwoord):

```bash
sudo raspi-config
```

## SSH

SSH werkt nu, maar vraagt steeds om een wachtwoord. Om dat te voorkomen:

Op de laptop:

```bash
cat ~/.ssh/id_ed25519.pub
```

Kopieer de regel (iets als `ssh-ed25519 AAA...`).

Daarna op de Raspberry Pi (op Pi OS eventueel eerst `mkdir ~/.ssh`, zie [PiMyLifeUp – Raspberry Pi Java](https://pimylifeup.com)):

```bash
mkdir -p ~/.ssh
vi ~/.ssh/authorized_keys
```

Plak de gekopieerde regel en sla het bestand op.

### Op je laptop
Maak op je latop een verwijzing aan naar de url van de raspberry pi, zodat je daar makkelijk bij kan komen.
Voeg daartoe een regel toe aan het bestand `/etc/hosts`:

`192.168.178.40  pi`

Vervang uiteraard het ip-adres door het juiste adres dat je eerder op de raspberry pi met `hostname -I` hebt opgehaald.

Nu moet je met `ssh pi` ook bij de raspberry pi kunnen komen.


## VI (for raspberry pi os)

`vi` op Debian werkt niet prettig, dus installeer `vim`:

```bash
sudo apt install vim
```

Maak daarna `~/.vimrc` aan (als die nog niet bestaat) en voeg `:set mouse=v` toe:

```bash
echo ":set mouse=v" > ~/.vimrc
```

(Hiermee blijft `Cmd+C` mogelijk terwijl je in `vi` zit.)

## JAVA

```bash
sudo apt install default-jre
```

Of op Pi OS (zie [PiMyLifeUp – Raspberry Pi Java](https://pimylifeup.com)):

```bash
curl -s https://azul.com | sudo gpg --dearmor -o /usr/share/keyrings/azul.gpg
echo "deb [arch=arm64 signed-by=/usr/share/keyrings/azul.gpg] https://azul.com stable main" | sudo tee /etc/apt/sources.list.d/zulu.list
sudo apt update
sudo apt install zulu21-jre
```

## DOCKER

Zie voor meer info [MariaDB – building a portable database server](https://mariadb.com):

```bash
sudo apt install docker.io -y
```

Docker bruikbaar maken zonder `sudo` (zie [Docker post-installation steps](https://docker.com)):

```bash
sudo groupadd docker
sudo usermod -aG docker $USER
```

Log daarna uit en opnieuw in.

### DOCKER-COMPOSE

```bash
sudo apt install docker-compose

cd ~
mkdir docker
cd docker
```

Maak de datamappen (bind-mounts) aan en zet de juiste eigenaar per container:

```bash
mkdir -p ~/docker/data/{prometheus,grafana,postgres,loki,alloy}

sudo chown -R 65534:65534 ~/docker/data/prometheus  # nobody
sudo chown -R 472:472 ~/docker/data/grafana           # grafana
sudo chown -R 70:70 ~/docker/data/postgres          # postgres (Alpine)
sudo chown -R 10001:10001 ~/docker/data/loki        # loki
# ~/docker/data/alloy draait standaard als root (UID 0), dus geen chown nodig
```

Kopieer de Compose-bestanden (inclusief `prometheus.yml` en `config.alloy`) vanaf je laptop:

```bash
scp vanuit home-monitor/docker/*.yml pi:~/docker
```

Kopieer ook `.env.example` vanaf je laptop naar die docker container en hernoem het naar `.env`.

```bash
scp vanuit home-monitor/docker/.env.example pi:~/docker/.env
```
Pas vervolgens op de raspberry pi het bestand .env aan en vul de wachtwoorden in. Deze zijn te vinden in 1Password.

Maak het netwerk aan en start de containers:

```bash
docker network create monitoring
docker-compose up -d
```

Controleer met `docker ps` dat alles draait:

```text
CONTAINER ID   IMAGE                   COMMAND                  CREATED          STATUS          PORTS                                       NAMES
8dae778e692c   grafana/alloy:v1.23.0   "/bin/alloy run --st…"   18 minutes ago   Up 11 minutes                                               docker_alloy_1
2e96b59b2318   grafana/loki:3          "/usr/bin/loki -conf…"   18 minutes ago   Up 18 minutes   3100/tcp                                    docker_loki_1
b906ebfce3dc   grafana/grafana         "/run.sh"                15 hours ago     Up 15 hours     0.0.0.0:3000->3000/tcp, :::3000->3000/tcp   docker_grafana_1
1b52930ea068   postgres:18-alpine      "docker-entrypoint.s…"   15 hours ago     Up 15 hours     0.0.0.0:5432->5432/tcp, :::5432->5432/tcp   home-monitor
3696c0b0eb17   prom/prometheus         "/bin/prometheus --c…"   15 hours ago     Up 15 hours     0.0.0.0:9090->9090/tcp, :::9090->9090/tcp   docker_prometheus_1
```


### Logrotatie instellen
Logrotatie instellen, zodat containerlogs niet onbeperkt groeien op de SSD (maximaal `3 × 10 MB = 30 MB` per container):

```bash
sudo tee /etc/docker/daemon.json > /dev/null <<'EOF'
{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  }
}
EOF
sudo systemctl restart docker
```

Bestaande containers nemen deze limiet pas over nadat ze opnieuw zijn aangemaakt.

```bash
docker-compose up -d --force-recreate
```

Controleren per container:

```bash
docker inspect --format '{{.Name}}: {{.HostConfig.LogConfig.Config}}' home-monitor docker_grafana_1 docker_prometheus_1 docker_loki_1 docker_alloy_1
```
Je moet nu voor alle vijf containers het volgende zien:
```terminaloutput
/home-monitor: map[max-file:3 max-size:10m]
/docker_grafana_1: map[max-file:3 max-size:10m]
/docker_prometheus_1: map[max-file:3 max-size:10m]
/docker_loki_1: map[max-file:3 max-size:10m]
/docker_alloy_1: map[max-file:3 max-size:10m]
```


## POSTGRES

Zie [OptimaData – how to run Postgres on Docker (part 1)](https://optimadata.nl).

Omdat `backup.sh` de dump als superuser `postgres` maakt (`pg_dumpall -U postgres --globals-only` gevolgd door `pg_dump -U postgres home-monitor`), zitten zowel de rollen (inclusief wachtwoordhashes) als de schema's en data al in `backup.sql`.

1. Download het gewenste `*_pgdb`-archief van Dropbox in een tijdelijke map en pak `./backup.sql` uit:

```bash
mkdir -p /tmp/home-monitor-restore
cd /tmp/home-monitor-restore
~/dropbox-uploader/dropbox_uploader.sh download Backup/home-monitor/<YYYYMMDD_HHMMSS>_pgdb backup.tar.gz
tar -xzf backup.tar.gz
```

2. Maak op een lege container eerst de database `home-monitor` aan als superuser `postgres` (geeft `already exists` als `POSTGRES_DB` dit al heeft gedaan, zie [PostgreSQL – CREATE DATABASE](https://postgresql.org)):

```bash
docker exec home-monitor /usr/local/bin/createdb -U postgres home-monitor
```

3. Zet `backup.sql` terug als superuser `postgres` (gebruik hier **wel** `-i`, omdat het bestand via stdin de container in gaat; PostgreSQL 18.7 verwerkt de `\restrict`- en `\unrestrict`-regels in de dump automatisch):

```bash
docker exec -i home-monitor /usr/local/bin/psql -U postgres -d home-monitor < backup.sql
```

- Bestaat een rol (zoals `home-monitor-app`) al, dan geeft `psql` bovenaan een onschuldige `already exists`-melding en gaat hij gewoon verder met de tabellen en data (gebruik daarom geen `ON_ERROR_STOP=1`).
- Alleen als je een oudere dump hebt die nog met `--no-role-passwords` is gemaakt, stel je daarna eenmalig het wachtwoord van `home-monitor-app` opnieuw in (zie [phoenixNAP – Postgres create user](https://phoenixnap.com)):

```bash
docker exec -i home-monitor /usr/local/bin/psql -U postgres -d home-monitor -c "ALTER ROLE \"home-monitor-app\" WITH PASSWORD '{{zie 1password}}';"
```

4. Ruim de tijdelijke map weer op:

```bash
cd ~
rm -rf /tmp/home-monitor-restore
```

## HOME-MONITOR

```bash
mkdir ~/application
mkdir ~/application/config
mkdir ~/application/home-monitor
```

Plaats `secrets.yml` in `~/application/config` met de juiste gegevens:

```yaml
home-monitor:
  datasource:
    username: home-monitor-app
    password: see 1password

  shelly:
    deviceId: see 1password
    authorizationKey: see 1password

  tuya:
    clientId: see 1password
    secret: see 1password
```

Voer op de laptop `git clone {home-monitor}` en `mvn clean deploy` uit; dit installeert de laatste versie in `repository` en start de applicatie op de Pi.

## INSTALL REPOSITORY UPDATE SCRIPTS

Maak de map aan en clone [repository-run-scripts op GitHub](https://github.com) (dit zet `run.sh` en `stop.sh` in `~/repository/repository-run-scripts/`):

```bash
mkdir ~/repository
git clone https://github.com ~/repository/repository-run-scripts
```

## TIME FOR A RESTART

```bash
sudo reboot now
```

Controleer met `ping pi` of de Pi weer up is:

* SSH werkt nog steeds
* `date` staat nog steeds goed
* `df -h /` draait nog steeds op `/dev/sda2` (SSD)
* `docker ps` toont een draaiende database, Grafana en Prometheus

## BASHRC

Kopieer onderstaande regels naar `~/.bashrc` voor een andere prompt (nice to have):

```bash
if [ "$color_prompt" = yes ]; then
    PS1='${debian_chroot:+($debian_chroot)}\[\033[01;32m\]\u@\h\[\033[00m\]:\[\033[01;34m\]\w\[\033[00m\]>'
else
    PS1='${debian_chroot:+($debian_chroot)}\u@\h:\w\$ '
fi
```

## DROPBOX SCRIPT
De backup (zowel home-monitor als grafana) wordt weggeschreven naar dropbox. Daarvoor hebben we een script nodig dat met dropbox communiceerrt. Het oorspronkelijke script is te vinden op 
 [Dropbox-Uploader op GitHub](https://github.com/andreafabrizi/Dropbox-Uploader). 

Hier zijn wat kleine foutjes ingeslopen doordat dropbox data anders door is gaan geven. De laatste versie heb ik in een eigen directory staan van deze repo, namelijk in \home-monitor-scripts.

Kopieer `dropbox_uploader.sh` naar de Pi:

Op de pi:
```bash
mkdir ~/dropbox-uploader
```
Local (op je laptop):
```bash
cd ~/Prive/home-monitor/home-monitor-scripts/
scp dropbox_uploader.sh pi:~/dropbox-uploader
```

Voer op de Pi uit en volg de aanwijzingen:

```bash
~/dropbox-uploader/dropbox_uploader list
```

## BACKUP SCRIPTS
Kopieer nu de backup scripts.

Op de pi:
```bash
mkdir ~/home-monitor-backup-script
```
Local (op je laptop):
```bash
cd ~/Prive/home-monitor/home-monitor-scripts/
scp backup_grafana.sh pi:~/home-monitor-backup-script
scp backup.sh pi:~/home-monitor-backup-script
```

## CRONTAB

Tot slot maak de crontab aan. Merk op dat in de crontab (naast het opstarten van de applicatie, alleen een backup gregeld wordt van de grafana-db. De data in postgres, wordt via de applicatie zelf geregeld ge gemonitord.

Local (op je laptop):
```bash
cd ~/Prive/home-monitor/home-monitor-scripts/
scp crontab_pi pi:~/home-monitor-backup-script
```

Op de pi:
```bash
crontab ~/home-monitor-backup-script/crontab_pi
```

## TINYTUYA (PYTHON)

Nodig voor het lokaal uitlezen van Tuya slimme stekkers vanuit de `home-monitor` applicatie. Op Raspberry Pi OS (`bookworm`) is een virtuele omgeving (`venv`) verplicht om pakketconflicten met het besturingssysteem te voorkomen.

1. Installeer `python3-venv` en `python3-pip` op de Pi:

```bash
sudo apt update
sudo apt install -y python3-venv python3-pip
```

2. Maak de map `~/tinytuya` aan en initialiseer de virtuele omgeving (`venv`):

```bash
mkdir -p ~/tinytuya
cd ~/tinytuya
python3 -m venv venv
```

3. Installeer `tinytuya` binnen deze virtuele omgeving:

```bash
~/tinytuya/venv/bin/pip install tinytuya
```

4. Kopieer het uitleesscript vanaf je laptop naar de Pi:

```bash
cd ~/Prive/home-monitor/home-monitor-scripts/
scp oneplug.py pi:~/tinytuya
```

5. Controleer of de installatie en het script werken:

```bash
~/tinytuya/venv/bin/python -c "import tinytuya; print(tinytuya.version)"
~/tinytuya/venv/bin/python ~/tinytuya/oneplug.py --id <DEVICE_ID> --ip <IP_ADRES> --key '<LOCAL_KEY>'
```

## INSTALL OOKLA'S SPEEDTEST.CLI

Voer op de Pi uit:

```bash
curl -s https://packagecloud.io | sudo bash
sudo apt install speedtest-cli
```

Controleer of het werkt:

```bash
speedtest --version
```

Resultaat ophalen (duurt 10–20 seconden):

```bash
speedtest --json
```

## GRAFANA DATASOURCES & EXPLORE-QUERIES

Indien mogelijk, zet dan de backup van grafana terug. (zie [Back-up en herstel van PostgreSQL (`home-monitor`) en Grafana](raspberry-pi-backup.md)). Die zorgt er ook voor dat de datasources in grafana worden goedgezet. Mocht dat niet lukken of kunnen, dan hieronder een beschrijving van het instellen van de gebruikte datasources.


Alle services draaien in hetzelfde Docker Compose-netwerk, dus Grafana spreekt ze aan op hun servicenaam uit `compose.yml` (niet op `localhost`). Je voegt ze toe via **Connections → Data sources → Add data source** en sluit elke koppeling af met **Save & test**.

| Datasource | Type in Grafana | URL / Host | Opmerking |
| :--- | :--- | :--- | :--- |
| **Loki** | Loki | `http://loki:3100` | Logs uit `~/application/home-monitor` via Alloy |
| **PostgreSQL** | PostgreSQL | `home-monitor:5432` (of `postgres:5432`) | Gebruiker `postgres`, wachtwoord uit `POSTGRES_PASSWORD` |
| **Prometheus** | Prometheus | `http://prometheus:9090` | Metrics uit je Prometheus-stack |
| **REST API** | Infinity (`yesoreyeram-infinity-datasource`) | Basis-URL optioneel (per panel instelbaar) | Al geïnstalleerd via `GF_INSTALL_PLUGINS` |

### 1. Loki koppelen
1. Kies **Loki** als datasource.
2. Vul bij **URL** `http://loki:3100` in.
3. Klik op **Save & test**.

### 2. PostgreSQL koppelen
1. Kies **PostgreSQL** als datasource.
2. Vul bij **Host URL** `home-monitor:5432` in (of de servicenaam `postgres:5432`).
3. Vul bij **Database name** de naam van je database in (standaard `postgres` als je geen `POSTGRES_DB` hebt gezet).
4. Vul bij **Username** `postgres` in en bij **Password** dezelfde waarde als `POSTGRES_PASSWORD` in `compose.yml`.
5. Zet **TLS/SSL Mode** op `disable` (standaard binnen het lokale Docker-netwerk).
6. Kies bij **Version** de hoogste beschikbare PostgreSQL-versie in de dropdown en klik op **Save & test**.

### 3. Prometheus koppelen
1. Kies **Prometheus** als datasource.
2. Vul bij **Prometheus server URL** `http://prometheus:9090` in.
3. Klik op **Save & test**.

### 4. REST-interfaces koppelen (Infinity)
De plugin `yesoreyeram-infinity-datasource` wordt via `GF_INSTALL_PLUGINS` in `compose.yml` automatisch meegeleverd.

1. Kies **Infinity** als datasource.
2. Laat **URL** eventueel leeg als je meerdere REST-endpoints aanroept, of vul een vaste basis-URL in (bijvoorbeeld `http://<host-of-servicenaam>:<poort>`).
3. Stel onder **Authentication** eventueel een API-key, Bearer token of Basic Auth in als je endpoint daarom vraagt.
4. Klik op **Save & test** en kies in een panel bij **Type** voor `JSON`, **Source** voor `URL` en vul het volledige endpoint-pad in.

### 5. Vaste Explore-queries voor Loki
Open **Explore**, selecteer **Loki** en gebruik een van deze queries:

```logql
# Alle foutmeldingen (inclusief samengevoegde Kotlin/Java stacktrace)
{job="home-monitor", level="ERROR"}

# Waarschuwingen en fouten samen
{job="home-monitor", level=~"WARN|ERROR"}

# Gedrag rond één meter of koppeling volgen (bijv. water)
{job="home-monitor"} |= "water"

# Alleen fouten rond HomeWizard Water
{job="home-monitor", level="ERROR"} |= "HomeWizard Water"
```

Klik bij een gevonden `ERROR`-regel op het menu (drie puntjes) en kies **Show context** om direct de logregels vlak vóór en ná de fout te bekijken.


## ONDERHOUD & SUPPORT (OS en JAVA 21)

- **Raspberry Pi OS (`bookworm`, Debian 12):** Wordt via Debian LTS ondersteund met beveiligingsupdates tot **30 juni 2028**. Een in-place upgrade naar `trixie` (Debian 13, LTS tot **30 juni 2030**) is niet nodig; stap bij voorkeur pas later over via een schone installatie op de SSD.
- **Java 21 (`zulu21-jre`, LTS):** Krijgt gratis updates via Azul Zulu tot **september 2031**. Upgraden naar Java 25 (`zulu25-jre`, ondersteund tot **september 2033**) is pas nodig als je op je laptop ook de JDK en het Maven-target meeneemt.
- **Reguliere patch-updates binnen de huidige versies:**

```bash
sudo apt update
sudo apt upgrade -y
java -version
cat /etc/os-release
```

### Automatische beveiligingsupdates (`unattended-upgrades`)

Installeer en activeer `unattended-upgrades` zodat beveiligingsupdates voor Debian 12 (`bookworm`) dagelijks automatisch worden bijgewerkt (zonder over te stappen naar een nieuwe Debian-release en zonder automatische herstart):

```bash
sudo apt install -y unattended-upgrades
sudo dpkg-reconfigure --priority=low unattended-upgrades
```

- Externe pakketbronnen (zoals `zulu21-jre` en `speedtest-cli`) vallen standaard buiten `unattended-upgrades` en werk je af en toe zelf bij met `sudo apt update` en `sudo apt upgrade -y`.
- Logs staan in `/var/log/unattended-upgrades/`.
- Testen zonder iets te installeren:

```bash
sudo unattended-upgrade --dry-run --debug
```

## IGNORE (NIET MEER NODIG)

### MONITOR RASPBERRY PI

Deze stap kun je overslaan als je de data niet gebruikt en niet aan Prometheus koppelt (zie [The Awesome Garage – monitor your Raspberry Pi](https://theawesomegarage.com)):

```bash
sudo apt-get install prometheus-node-exporter
```
check: http://local.pi:9100/metrics ==> should exists after install
je kan dit aan prometheus koppelen, maar dat heb ik niet gedaan.

### TINYTUYA (not used, just described)

Nodig voor het ophalen van data uit Tuya-clients (stekkers voor energiemonitoring). Dit maakt een `~/domoticz`-gebruiker aan met de benodigde `tinytuya`-bestanden (zie [tinytuya op GitHub](https://github.com)).

Installeren op laptop (als lokale admin):

```bash
python3 -m pip install tinytuya
```

Installeren op Raspberry Pi:

```bash
sudo pip3 install tinytuya -t /home/domoticz/Domoticz_Python_Environmen
```

