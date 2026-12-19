ALTER TABLE manual_heath_correction RENAME TO manual_heat_correction;
ALTER TABLE manual_heat_correction RENAME COLUMN heath_gj TO heat_gj;
ALTER TABLE manual_heat_correction RENAME COLUMN heath_gj_beforecorrection TO heat_gj_beforecorrection;

ALTER TABLE heath RENAME TO heat;
ALTER TABLE heat RENAME COLUMN heath_gj TO heat_gj;
ALTER TABLE heat ADD COLUMN IF NOT EXISTS volume_m3 DECIMAL(14,4);

