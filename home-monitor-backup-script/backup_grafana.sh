#!/usr/bin/env bash

backuptime=$(date +%Y%m%d_%H%M%S)
backupdir=/tmp/grafana-backup
uploader=~/dropbox-uploader/dropbox_uploader.sh
dropbox_dir="Backup/grafana"
cutoff=$(date -d "28 days ago" +%Y%m%d)

mkdir -p "$backupdir"
cd "$backupdir"

docker stop docker_grafana_1 > /dev/null
sudo cp /home/martinschijf/docker/data/grafana/grafana.db "$backupdir/grafana.db"
sudo chown "$(id -u):$(id -g)" "$backupdir/grafana.db"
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

rm -f "$backupdir/backup.tar.gz" "$backupdir/grafana.db"
rmdir "$backupdir"
