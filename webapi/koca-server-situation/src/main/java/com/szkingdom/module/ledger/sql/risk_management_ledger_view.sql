CREATE OR REPLACE VIEW V_TSGZ_LEDGER_RISK_MANAGEMENT AS
with `main_agg` as (select `TSGZ_INDICATOR_DATA`.`ORG_CODE`                                                  AS `ORG_CODE`,
                           `TSGZ_INDICATOR_DATA`.`REPORT_YEAR`                                               AS `REPORT_YEAR`,
                           max((case
                                    when (`TSGZ_INDICATOR_DATA`.`INDICATOR_CODE` = '1010101')
                                        then nullif(trim(`TSGZ_INDICATOR_DATA`.`INDICATOR_VALUE`), '') end)) AS `ORG_NAME`,
                           max((case
                                    when (`TSGZ_INDICATOR_DATA`.`INDICATOR_CODE` = '1010107')
                                        then nullif(trim(`TSGZ_INDICATOR_DATA`.`INDICATOR_VALUE`), '') end)) AS `CSRC_REGION_NAME`,
                           max((case
                                    when (`TSGZ_INDICATOR_DATA`.`INDICATOR_CODE` = '1010104')
                                        then nullif(trim(`TSGZ_INDICATOR_DATA`.`INDICATOR_VALUE`), '') end)) AS `ORG_TYPE`,
                           sum((case
                                    when ((`TSGZ_INDICATOR_DATA`.`INDICATOR_CODE` = '2010104') and
                                          (nullif(trim(`TSGZ_INDICATOR_DATA`.`INDICATOR_VALUE`), '') is not null))
                                        then 1
                                    else 0 end))                                                             AS `LEVEL_PROTECTION_SYSTEM_COUNT`,
                           max((case
                                    when (`TSGZ_INDICATOR_DATA`.`PARENT_ID` like '2080%')
                                        then `TSGZ_INDICATOR_DATA`.`UPDATED_AT` end))                        AS `SUPPLY_CHAIN_UPDATE_TIME`
                    from `TSGZ_INDICATOR_DATA`
                    where ((`TSGZ_INDICATOR_DATA`.`INDICATOR_CODE` in
                            ('1010101', '1010107', '1010104', '2010104', '2020103', '2030103', '2040102', '2060105',
                             '2090107', '1060603')) or (`TSGZ_INDICATOR_DATA`.`PARENT_ID` like '2080%'))
                    group by `TSGZ_INDICATOR_DATA`.`ORG_CODE`, `TSGZ_INDICATOR_DATA`.`REPORT_YEAR`
                    having ((count((case
                                        when (`TSGZ_INDICATOR_DATA`.`INDICATOR_CODE` in
                                              ('2010104', '2020103', '2030103', '2040102', '2060105', '2090107',
                                               '1060603')) then 1 end)) > 0) or
                            (count((case when (`TSGZ_INDICATOR_DATA`.`PARENT_ID` like '2080%') then 1 end)) > 0))),
     `latest_raw` as (select `TSGZ_INDICATOR_DATA`.`ORG_CODE`                                                   AS `ORG_CODE`,
                             `TSGZ_INDICATOR_DATA`.`REPORT_YEAR`                                                AS `REPORT_YEAR`,
                             `TSGZ_INDICATOR_DATA`.`INDICATOR_CODE`                                             AS `INDICATOR_CODE`,
                             nullif(trim(`TSGZ_INDICATOR_DATA`.`INDICATOR_VALUE`), '')                          AS `INDICATOR_VALUE`,
                             row_number() OVER (PARTITION BY `TSGZ_INDICATOR_DATA`.`ORG_CODE`,`TSGZ_INDICATOR_DATA`.`REPORT_YEAR`,`TSGZ_INDICATOR_DATA`.`INDICATOR_CODE` ORDER BY coalesce(
                                     `TSGZ_INDICATOR_DATA`.`UPDATED_AT`,
                                     `TSGZ_INDICATOR_DATA`.`CREATED_AT`) desc,`TSGZ_INDICATOR_DATA`.`ID` desc ) AS `rn`
                      from `TSGZ_INDICATOR_DATA`
                      where ((`TSGZ_INDICATOR_DATA`.`INDICATOR_CODE` in
                              ('2020103', '2030103', '2040102', '2060105', '2090107', '1060603')) and
                             (nullif(trim(`TSGZ_INDICATOR_DATA`.`INDICATOR_VALUE`), '') is not null))),
     `latest_pivot` as (select `latest_raw`.`ORG_CODE`                                AS `ORG_CODE`,
                               `latest_raw`.`REPORT_YEAR`                             AS `REPORT_YEAR`,
                               max((case
                                        when (`latest_raw`.`INDICATOR_CODE` = '2020103')
                                            then `latest_raw`.`INDICATOR_VALUE` end)) AS `COMMERCIAL_CRYPTO_ASSESSMENT_TIME`,
                               max((case
                                        when (`latest_raw`.`INDICATOR_CODE` = '2030103')
                                            then `latest_raw`.`INDICATOR_VALUE` end)) AS `CII_PROTECTION_ASSESSMENT_TIME`,
                               max((case
                                        when (`latest_raw`.`INDICATOR_CODE` = '2040102')
                                            then `latest_raw`.`INDICATOR_VALUE` end)) AS `ATTACK_DEFENSE_DRILL_TIME`,
                               max((case
                                        when (`latest_raw`.`INDICATOR_CODE` = '2060105')
                                            then `latest_raw`.`INDICATOR_VALUE` end)) AS `MAJOR_CHANGE_PLAN_REPORT_TIME`,
                               max((case
                                        when (`latest_raw`.`INDICATOR_CODE` = '2090107')
                                            then `latest_raw`.`INDICATOR_VALUE` end)) AS `LATEST_MAJOR_CHANGE_TIME`,
                               max((case
                                        when (`latest_raw`.`INDICATOR_CODE` = '1060603')
                                            then `latest_raw`.`INDICATOR_VALUE` end)) AS `IMPORTANT_SYSTEM_STRESS_TEST_TIME`
                        from `latest_raw`
                        where (`latest_raw`.`rn` = 1)
                        group by `latest_raw`.`ORG_CODE`, `latest_raw`.`REPORT_YEAR`)
select `d`.`ORG_CODE`                                                   AS `ORG_CODE`,
       `d`.`REPORT_YEAR`                                                AS `REPORT_YEAR`,
       `d`.`ORG_NAME`                                                   AS `ORG_NAME`,
       `d`.`CSRC_REGION_NAME`                                           AS `CSRC_REGION_NAME`,
       `d`.`ORG_TYPE`                                                   AS `ORG_TYPE`,
       coalesce(`d`.`LEVEL_PROTECTION_SYSTEM_COUNT`, 0)                 AS `LEVEL_PROTECTION_SYSTEM_COUNT`,
       `p`.`COMMERCIAL_CRYPTO_ASSESSMENT_TIME`                          AS `COMMERCIAL_CRYPTO_ASSESSMENT_TIME`,
       `p`.`CII_PROTECTION_ASSESSMENT_TIME`                             AS `CII_PROTECTION_ASSESSMENT_TIME`,
       `p`.`ATTACK_DEFENSE_DRILL_TIME`                                  AS `ATTACK_DEFENSE_DRILL_TIME`,
       `p`.`MAJOR_CHANGE_PLAN_REPORT_TIME`                              AS `MAJOR_CHANGE_PLAN_REPORT_TIME`,
       `p`.`LATEST_MAJOR_CHANGE_TIME`                                   AS `LATEST_MAJOR_CHANGE_TIME`,
       date_format(`d`.`SUPPLY_CHAIN_UPDATE_TIME`, '%Y-%m-%d %H:%i:%s') AS `SUPPLY_CHAIN_UPDATE_TIME`,
       `p`.`IMPORTANT_SYSTEM_STRESS_TEST_TIME`                          AS `IMPORTANT_SYSTEM_STRESS_TEST_TIME`
from (`main_agg` `d` left join `latest_pivot` `p`
      on (((`d`.`ORG_CODE` = `p`.`ORG_CODE`) and (`d`.`REPORT_YEAR` = `p`.`REPORT_YEAR`))));