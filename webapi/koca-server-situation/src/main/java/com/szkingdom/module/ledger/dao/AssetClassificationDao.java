package com.szkingdom.module.ledger.dao;

import com.szkingdom.module.ledger.asset.AssetClassificationModels.*;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface AssetClassificationDao {
    List<Bucket> drillDistribution(Scope scope);
    List<Column> definitions();
    List<DictionaryItem> dictionaryItems(@Param("dictCodes") List<String> dictCodes);
    List<String> filterRegions(@Param("regionName") String regionName);
    List<String> auditScopeNames();
    List<Bucket> organizationReports(Scope scope);
    List<String> years(@Param("regionName") String regionName);
    Totals totals(Scope scope);
    List<Root> roots(Scope scope);
    List<Value> values(Scope scope);
    List<Value> commonValues(Scope scope);
    List<Bucket> distribution(Scope scope);
    List<Bucket> organizationDistribution(Scope scope);
    List<Bucket> pairedDistribution(Scope scope);
    List<Bucket> peopleTotals(Scope scope);
    List<Bucket> recoveryDistribution(Scope scope);
    List<Bucket> directDistribution(Scope scope);
    List<Bucket> levelProtectionCoverage(Scope scope);
    List<Bucket> levelProtectionAssessment(Scope scope);
    List<Bucket> options(Scope scope);
}
