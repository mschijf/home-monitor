# Back-up en herstel van PostgreSQL (`home-monitor`)

## Overzicht

- **Container:** `home-monitor` (PostgreSQL `18.7`)
- **Database:** `home-monitor` (applicatiegebruiker `home-monitor-app`)
- **Back-upgebruiker:** `postgres` (superuser)
- **Script:** `backup.sh` (wordt elke 2 uur uitgevoerd)
- **Inhoud back-up:** Rollen en globale instellingen (`pg_dumpall --globals-only`) + volledige SQL-dump van database `home-monitor` (`pg_dump`)
- **Compressie:** `tar -czf` naar `backup.tar.gz` (bevat `./backup.sql`)
- **Externe opslag:** Dropbox via `~/dropbox-uploader/dropbox_uploader.sh` onder `Backup/home-monitor/<YYYYMMDD_HHMMSS>_pgdb` (let op: de bestandsextensie `.tar.gz` staat niet in het doelpad op Dropbox, maar het bestand zelf is wel een gzip-gecomprimeerd tar-archief)

## 1. Hoe de back-up werkt (`backup.sh`)

```bash
backuptime=$(date +%Y%m%d_%H%M%S)

backupdir=/tmp/home-monitor-backup
mkdir -p $backupdir
cd $backupdir

docker exec home-monitor sh -c '/usr/local/bin/pg_dumpall -U postgres --globals-only && /usr/local/bin/pg_dump -U postgres home-monitor' > backup.sql
tar -czf backup.tar.gz ./backup.sql

dropbox_target=Backup/home-monitor/${backuptime}_pgdb
~/dropbox-uploader/dropbox_uploader.sh -q upload $backupdir/backup.tar.gz $dropbox_target

echo -n $dropbox_target
echo -n "  "
du $backupdir/backup.tar.gz

rm backup.tar.gz
rm backup.sql
rmdir $backupdir
```

### Stappen in het script

1. **Tijdstempel en werkmap:** Maakt `/tmp/home-monitor-backup` aan en slaat de actuele datum en tijd op in `backuptime` (`YYYYMMDD_HHMMSS`).
2. **SQL-dump maken:** Voert in één `docker exec`-aanroep (zonder `-i`) twee commando's uit als superuser `postgres` en schrijft de platte SQL-uitvoer naar `backup.sql`:
   - `pg_dumpall -U postgres --globals-only`: exporteert rollen en globale objecten.
   - `pg_dump -U postgres home-monitor`: exporteert schema en data van de database `home-monitor`.
   *(Staat `--no-role-passwords` in jouw script nog achter `--globals-only`, dan worden wachtwoordhashes weggelaten en stel je na herstel op een lege container eenmalig het wachtwoord van `home-monitor-app` opnieuw in.)*
3. **Comprimeren:** Pakt `./backup.sql` in als `backup.tar.gz`.
4. **Uploaden en loggen:** Uploadt `backup.tar.gz` stil (`-q`) naar Dropbox onder `Backup/home-monitor/${backuptime}_pgdb` en print het doelpad plus de bestandsgrootte (`du`).
5. **Opruimen:** Verwijdert `backup.tar.gz`, `backup.sql` en de tijdelijke map `/tmp/home-monitor-backup`.

## 2. Back-up controleren

Download het nieuwste archief van Dropbox in een tijdelijke map en inspecteer `backup.sql`:

```bash
~/dropbox-uploader/dropbox_uploader.sh list Backup/home-monitor
mkdir -p /tmp/check-backup
cd /tmp/check-backup
~/dropbox-uploader/dropbox_uploader.sh download Backup/home-monitor/<YYYYMMDD_HHMMSS>_pgdb backup.tar.gz
tar -xzf backup.tar.gz
ls -lh backup.sql
head -n 30 backup.sql
grep -E '^(CREATE|ALTER) ROLE ' backup.sql
grep -c '^CREATE TABLE ' backup.sql
tail -n 10 backup.sql
```

Waar je op let:

- `head -n 30` begint met `-- PostgreSQL database cluster dump`.
- `CREATE ROLE` / `ALTER ROLE` toont de rollen (zoals `home-monitor-app`).
- `grep -c '^CREATE TABLE '` is groter dan `0`.
- `tail -n 10` bevat `-- PostgreSQL database dump complete` en sluit sinds PostgreSQL 17.6 / 18 standaard af met `\unrestrict <sleutel>` (gekoppeld aan `\restrict <sleutel>` bovenaan de dump als beveiliging in `psql`).

Ruim daarna de tijdelijke map weer op:

```bash
cd ~
rm -rf /tmp/check-backup
```

## 3. Back-up terugzetten

### Stap 1: Archief downloaden en uitpakken

Download het gewenste bestand van Dropbox (vervang `<YYYYMMDD_HHMMSS>` door de gekozen tijdstempel) en pak `./backup.sql` uit:

```bash
mkdir -p /tmp/home-monitor-restore
cd /tmp/home-monitor-restore
~/dropbox-uploader/dropbox_uploader.sh download Backup/home-monitor/<YYYYMMDD_HHMMSS>_pgdb backup.tar.gz
tar -xzf backup.tar.gz
```

### Stap 2: `backup.sql` terugzetten in een bestaande database

Gebruik hier **wel** `-i` bij `docker exec`, omdat `backup.sql` via stdin de container in gaat:

```bash
docker exec -i home-monitor /usr/local/bin/psql -U postgres -d home-monitor < backup.sql
```

- Bestaat de rol `home-monitor-app` al, dan geeft `psql` bovenaan de onschuldige melding `role "home-monitor-app" already exists` en gaat daarna gewoon verder met de tabellen en data (gebruik daarom geen `ON_ERROR_STOP=1`).

### Stap 3: Extra stappen bij een volledig nieuwe/lege container

1. Maak eerst de lege database `home-monitor` aan met de superuser `postgres`:

```bash
docker exec home-monitor /usr/local/bin/createdb -U postgres home-monitor
```

2. Zet de dump terug met `postgres`, zodat de `CREATE ROLE`-statements uit het `--globals-only`-deel voldoende rechten hebben:

```bash
docker exec -i home-monitor /usr/local/bin/psql -U postgres -d home-monitor < backup.sql
```

3. Alleen als `--no-role-passwords` nog in `backup.sh` staat, stel je het wachtwoord van `home-monitor-app` eenmalig opnieuw in:

```bash
docker exec -i home-monitor /usr/local/bin/psql -U postgres -d home-monitor -c "ALTER ROLE \"home-monitor-app\" WITH PASSWORD '<nieuw-wachtwoord>';"
```

### Stap 4: Tijdelijke bestanden opruimen

```bash
cd ~
rm -rf /tmp/home-monitor-restore
```

## Aandachtspunten

- **Buiten scope van deze back-up:** Grafana (`/home/martinschijf/docker/data/grafana`, inclusief `grafana.db`) en Prometheus (`/home/martinschijf/docker/data/prometheus`) worden door `backup.sh` niet meegenomen.
