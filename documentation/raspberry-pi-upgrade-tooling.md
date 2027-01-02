# Upgraden van Prometheus, Grafana, PostgreSQL, Loki en Alloy

## Overzicht van de setup

- **Compose-bestand:** `/home/martinschijf/docker/compose.yml` (beheerd met `docker-compose`)
- **Blijvende data op de host:**
  - Prometheus: `/home/martinschijf/docker/data/prometheus` → `/prometheus` (eigenaar `65534:65534`)
  - Grafana: `/home/martinschijf/docker/data/grafana` → `/var/lib/grafana` (eigenaar `472:472`, met `GF_INSTALL_PLUGINS=yesoreyeram-infinity-datasource`)
  - PostgreSQL: `/home/martinschijf/docker/data/postgres` → `/var/lib/postgresql` (eigenaar `70:70`, data in `/var/lib/postgresql/18/docker`)
  - Loki: `/home/martinschijf/docker/data/loki` → `/loki` (eigenaar `10001:10001`)
  - Alloy: `/home/martinschijf/docker/data/alloy` → `/var/lib/alloy/data`
- **Containernamen:**
  - Prometheus: `docker_prometheus_1`
  - Grafana: `docker_grafana_1`
  - PostgreSQL: `home-monitor`
  - Loki: `docker_loki_1`
  - Alloy: `docker_alloy_1`
- **Java-applicatie `home-monitor` stoppen en starten:**
  - Stoppen: `~/repository/repository-run-scripts/stop.sh home-monitor`
  - Starten: `~/repository/repository-run-scripts/run.sh ms home-monitor`

## Huidige versies controleren

```bash
docker exec docker_prometheus_1 prometheus --version
docker exec docker_grafana_1 grafana server -v
docker exec home-monitor postgres --version
docker exec docker_loki_1 loki -version
docker exec docker_alloy_1 alloy --version
grep -E 'image:' /home/martinschijf/docker/compose.yml
```

## 1. Prometheus upgraden

In `compose.yml` staat `image: prom/prometheus` (dus `latest`). De TSDB-data staat buiten de container in `/home/martinschijf/docker/data/prometheus`.

```bash
cd ~/docker
docker-compose pull prometheus
docker-compose up -d --no-deps prometheus
```

Controleer de versie en status:

```bash
docker ps --filter name=docker_prometheus_1
docker exec docker_prometheus_1 prometheus --version
```

## 2. Grafana upgraden

In `compose.yml` staat `image: grafana/grafana` (dus `latest`) en `GF_INSTALL_PLUGINS=yesoreyeram-infinity-datasource`. De database `grafana.db` en plugins staan in `/home/martinschijf/docker/data/grafana`.

### Stap 1: Veilige kopie van `grafana.db` maken

```bash
docker stop docker_grafana_1
sudo cp /home/martinschijf/docker/data/grafana/grafana.db ~/grafana.db.bak
docker start docker_grafana_1
ls -lh ~/grafana.db.bak
```

### Stap 2: Nieuwe image ophalen en container vervangen

```bash
cd ~/docker
docker-compose pull grafana
docker-compose up -d --no-deps grafana
```

### Stap 3: Logs en versie controleren

```bash
docker-compose logs --tail=50 grafana
docker exec docker_grafana_1 grafana server -v
```

Controleer in de browser of het dashboard, Prometheus, PostgreSQL en de Infinity REST-calls allemaal laden.

### Terugzetten van `grafana.db.bak` (alleen bij problemen)

```bash
docker stop docker_grafana_1
sudo cp ~/grafana.db.bak /home/martinschijf/docker/data/grafana/grafana.db
sudo rm -f /home/martinschijf/docker/data/grafana/grafana.db-wal /home/martinschijf/docker/data/grafana/grafana.db-shm
sudo chown -R 472:472 /home/martinschijf/docker/data/grafana
docker start docker_grafana_1
```

## 3. PostgreSQL upgraden

### A. Kleine patch-upgrade binnen dezelfde major versie (bijv. `18.x` → `18.y`)

In `compose.yml` staat `image: postgres:18-alpine`. Binnen dezelfde major versie blijft `/home/martinschijf/docker/data/postgres` direct bruikbaar:

```bash
~/repository/repository-run-scripts/stop.sh home-monitor
cd ~/docker
docker-compose pull postgres
docker-compose up -d --no-deps postgres
docker exec home-monitor postgres --version
~/repository/repository-run-scripts/run.sh ms home-monitor
```

### B. Major upgrade (zoals `14.x` → `18.x`, via dump & restore)

Een nieuwe major versie opent geen oud cluster direct; zet de database daarom over via een SQL-dump.

1. Stop de Java-applicatie `home-monitor` zodat er tijdens de migratie niets wordt weggeschreven:

```bash
~/repository/repository-run-scripts/stop.sh home-monitor
```

2. Maak een volledige dump (rollen + database `home-monitor`) en controleer de bestandsgrootte:

```bash
docker exec home-monitor sh -c '/usr/local/bin/pg_dumpall -U postgres --globals-only && /usr/local/bin/pg_dump -U postgres home-monitor' > ~/pg_upgrade.sql
ls -lh ~/pg_upgrade.sql
```

3. Pas de image-tag in `/home/martinschijf/docker/compose.yml` aan (bijvoorbeeld `image: postgres:18-alpine`) met de mount `/home/martinschijf/docker/data/postgres:/var/lib/postgresql`.

4. Haal de nieuwe image op en maak de Postgres-container opnieuw aan:

```bash
cd ~/docker
docker-compose pull postgres
docker-compose up -d --no-deps postgres
```

5. Weigert de nieuwe container te starten (status `Restarting (1)`) omdat er nog oude major-versiebestanden in `/home/martinschijf/docker/data/postgres` staan, maak de map dan schoon aan met eigenaar `70:70` en start opnieuw:

```bash
docker stop home-monitor
sudo rm -rf /home/martinschijf/docker/data/postgres
sudo mkdir -p /home/martinschijf/docker/data/postgres
sudo chown 70:70 /home/martinschijf/docker/data/postgres
docker start home-monitor
docker ps --filter name=home-monitor
```

6. Wacht tot `home-monitor` stabiel op `Up` staat (met poort `5432`), maak de database aan (geeft `already exists` als `POSTGRES_DB` dit al deed) en zet de dump terug:

```bash
docker exec home-monitor /usr/local/bin/createdb -U postgres home-monitor
docker exec -i home-monitor /usr/local/bin/psql -U postgres -d home-monitor < ~/pg_upgrade.sql
```

7. Controleer de versie en `data_directory` (`/var/lib/postgresql/18/docker`):

```bash
docker exec home-monitor postgres --version
docker exec home-monitor /usr/local/bin/psql -U postgres -c "SHOW data_directory;"
```

8. Start de Java-applicatie `home-monitor` weer op:

```bash
~/repository/repository-run-scripts/run.sh ms home-monitor
```

## 4. Loki en Alloy upgraden

### A. Loki upgraden

In `compose.yml` staat `image: grafana/loki:3`. Binnen versie `3.x` kan de container direct worden bijgewerkt terwijl de logdata behouden blijft in `/home/martinschijf/docker/data/loki`.

```bash
cd ~/docker
docker-compose pull loki
docker-compose up -d --no-deps loki
```

Controleer de status, logs en versie (en herstart daarna Alloy zodat de verbinding met Loki direct hersteld is):

```bash
docker ps --filter name=docker_loki_1
docker exec docker_loki_1 loki -version
docker-compose logs --tail=30 loki
docker-compose restart alloy
```

*(Let op: bij een toekomstige major upgrade naar `grafana/loki:4` eerst de release notes controleren op eventuele wijzigingen in `local-config.yaml`).*

### B. Alloy upgraden

In `compose.yml` staat een vaste versietag voor Alloy (bijvoorbeeld `image: grafana/alloy:v1.23.0`). De positie-data (welke logregels al verwerkt zijn) staat in `/home/martinschijf/docker/data/alloy`.

1. Pas het versienummer in `/home/martinschijf/docker/compose.yml` aan naar de gewenste nieuwe release (bijvoorbeeld `image: grafana/alloy:v1.24.0`).
2. Haal de nieuwe image op en vervang de container:

```bash
cd ~/docker
docker-compose pull alloy
docker-compose up -d --no-deps alloy
```

3. Controleer of de configuratie (`config.alloy`) foutloos wordt ingeladen en of er geen foutmeldingen in de logs staan:

```bash
docker ps --filter name=docker_alloy_1
docker exec docker_alloy_1 alloy --version
docker-compose logs --tail=30 alloy
```

Controleer daarna in Grafana (via *Explore* → *Loki*) of nieuwe logregels van `home-monitor` nog steeds binnenkomen.

## 5. Oude Docker-images opruimen

Na een upgrade blijven vervangen images staan als `<none>` (dangling images). Oude images met een expliciete versietag (zoals `postgres:14-alpine` of `grafana/alloy:v1.23.0`) haal je gericht weg met `docker rmi`. Draaiende containers en `/home/martinschijf/docker/data/*` blijven daarbij onaangeraakt.

```bash
docker images -a
docker image prune -f
docker rmi postgres:<oude-versie>-alpine
docker rmi grafana/alloy:<oude-versie>
docker system df
```

Zie je bij `docker system df` onder `Local Volumes` nog ongebruikte oude volumes (`ACTIVE: 0`), dan ruim je die pas op nadat alles stabiel draait:

```bash
docker volume prune -f
```
