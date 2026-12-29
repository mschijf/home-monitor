backuptime=$(date +%Y%m%d_%H%M%S)

backupdir=/tmp/home-monitor-backup 
mkdir -p $backupdir
cd $backupdir

docker exec home-monitor sh -c '/usr/local/bin/pg_dumpall -U postgres --globals-only && /usr/local/bin/pg_dump -U postgres home-monitor' > backup.sql
#docker exec home-monitor sh -c '/usr/local/bin/pg_dumpall -U home-monitor-app --globals-only --no-role-passwords && /usr/local/bin/pg_dump -U home-monitor-app home-monitor' > backup.sql
tar -czf backup.tar.gz ./backup.sql

dropbox_target=Backup/home-monitor/${backuptime}_pgdb
~/dropbox-uploader/dropbox_uploader.sh -q upload $backupdir/backup.tar.gz $dropbox_target

echo -n $dropbox_target
echo -n "  "
du $backupdir/backup.tar.gz

rm backup.tar.gz
rm backup.sql
rmdir $backupdir
