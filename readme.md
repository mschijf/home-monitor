# home-monitor

Applicatie voor **home-monitoring**: electricity, water, Tado (temperatuur), heat (stadsverwarming), Shelly (thermometer), Tuya (smart plugs) en WeatherAPI.

## Architectuur & onderdelen

- **Applicatie:** Java (`home-monitor`), gebouwd met Maven (`mvn clean deploy`) en op de Raspberry Pi beheerd via `~/repository/repository-run-scripts/run.sh` en `stop.sh`.
- **Opslag & visualisatie (Docker / `docker-compose`):**
  - **PostgreSQL** (`home-monitor`, poort `5432`) voor meetdata
  - **Prometheus** (`docker_prometheus_1`, poort `9090`) voor metrics
  - **Grafana** (`docker_grafana_1`, poort `3000`, inclusief de `yesoreyeram-infinity-datasource`-plugin voor REST-calls) voor dashboards
- **Productieomgeving:** Raspberry Pi 4 met Raspberry Pi OS Bookworm 64-bit, draaiend vanaf een Samsung 870 EVO 250 GB SSD (via StarTech USB 3.0-naar-SATA-kabel).
- **Configuratie & secrets:** `~/application/config/secrets.yml` (credentials voor database, Shelly en Tuya; niet in Git opnemen).

## Documentatie

Alle handleidingen staan in [`documentation/`](documentation/):

1. [Raspberry Pi installatie vanaf scratch (op SSD)](documentation/raspberry-pi-install.md) — OS flashen, SSH/Vim/Java, Docker en `docker-compose`, database-initialisatie, `secrets.yml`, `repository-run-scripts`, Dropbox-back-up en Speedtest CLI.
2. [Raspberry Pi klonen van microSD naar SSD](documentation/raspberry-pi-clone.md) — systeem en bootloader bijwerken, klonen via SSH met `rpi-clone`, bootvolgorde (`BOOT_ORDER=0xf14`) instellen en TRIM (`fstrim.timer`) activeren.
3. [Upgraden van Prometheus, Grafana en PostgreSQL](documentation/raspberry-pi-upgrade-tooling.md) — versies controleren, veilige back-up van `grafana.db` en PostgreSQL-dump/restore bij major upgrades.
4. [Back-up en herstel van PostgreSQL (`home-monitor`) en Grafana](documentation/raspberry-pi-backup.md) — 2-uurlijkse SQL-dump als superuser `postgres` (rollen + database) via `backup.sh` en dagelijkse Grafana-back-up (`grafana.db`, 28 dagen bewaard) om `03:00` via `backup_grafana.sh` naar Dropbox, inclusief controle en herstel.

## Lokaal draaien

1. Doe een `git pull` van de applicatie (of `git clone` als je de repository nog niet lokaal hebt):

```bash
git pull
```

2. Zorg ervoor dat **Rancher Desktop** (voor Docker en `docker-compose`) er is en start deze op zodat de Docker-engine actief is.
3. Start de ondersteunende services vanuit de root-map:

```bash
docker-compose -f compose.yml up -d
```

4. Lokaal staat het ophalen van data uit of gemockt. Wil je testen, haal dan de secrets -indien nodig - op uit 1password.
