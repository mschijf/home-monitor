#!/usr/bin/env bash
set -euo pipefail

export PATH="/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin"

backuptime=$(date +%Y%m%d_%H%M%S)
backupdir=/tmp/grafana-backup
uploader=~/dropbox-uploader/dropbox_uploader.sh
dropbox_dir="Backup/grafana"
cutoff=$(date -d "28 days ago" +%Y%m%d)

mkdir -p "$backupdir"
trap 'docker start docker_grafana_1 >/dev/null 2>&1 || true; rm -rf "$backupdir"' EXIT
cd "$backupdir"

docker stop docker_grafana_1 > /dev/null
docker cp docker_grafana_1:/var/lib/grafana/grafana.db "$backupdir/grafana.db"
docker start docker_grafana_1 > /dev/null

tar -czf backup.tar.gz ./grafana.db

dropbox_target="${dropbox_dir}/${backuptime}_grafana"
"$uploader" -q upload "$backupdir/backup.tar.gz" "$dropbox_target"

"$uploader" list "$dropbox_dir" | awk '/_grafana$/ {print $NF}' | while read -r fname; do
    fdate=$(echo "$fname" | cut -c1-8)
    case "$fdate" in
        [0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9])
            if [ "$fdate" -lt "$cutoff" ]; then
                "$uploader" -q delete "${dropbox_dir}/${fname}"
            fi
            ;;
    esac
done
