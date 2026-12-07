<template>
  <page-wrapper
    class="asset-wrapper"
    content-full-height
    :content-style="{ minHeight: 0, overflow: 'hidden' }"
  >
    <div class="asset-scroll" role="region" aria-label="资产分类统计可滚动内容" tabindex="0">
      <div v-loading="initialLoading" class="asset-page" :class="scope.presentation.pageClass">
        <div class="selector-bar">
          <label for="asset-category">一级分类：</label>
          <el-select
            id="asset-category"
            class="category-select"
            :model-value="scope.category"
            :disabled="!scope.categories.length"
            aria-label="资产分类"
            @change="scope.selectCategory"
          >
            <el-option v-for="item in scope.categories" :key="item" :value="item" :label="item" />
          </el-select>
          <div class="selector-meta"><span>信息技术台账 / 资产分类统计</span></div>
        </div>
        <main class="main">
          <header class="section-head">
            <h1>{{ scope.category || "资产分类统计" }}</h1>
            <div class="toolbar year-controls">
              <label>{{ scope.presentation.isChange ? "报送年度" : "数据年度" }}</label>
              <el-select
                v-model="scope.year"
                :disabled="!scope.years.length"
                :aria-label="scope.presentation.isChange ? '报送年度' : '数据年度'"
                @change="scope.reloadScope"
              >
                <el-option
                  v-for="item in scope.years"
                  :key="item"
                  :value="item"
                  :label="item + '年'"
                />
              </el-select>
            </div>
          </header>
          <el-alert v-if="pageError" :title="pageError" type="error" show-icon :closable="false" />
          <el-empty
            v-if="!initialLoading && !scope.years.length"
            description="授权范围内暂无已同步年度数据"
          />
          <template v-else>
            <section
              v-loading="dashboard.loading"
              class="statistics-panel"
              aria-label="资产统计图表"
            >
              <el-alert
                v-if="dashboard.error"
                :title="dashboard.error"
                type="error"
                :closable="false"
              />
              <asset-dashboard
                v-if="dashboard.statistics"
                :category="scope.category"
                :group-code="scope.groupCode"
                :group-name="scope.group?.name || ''"
                :unit="scope.group?.unit || ''"
                :statistics="dashboard.statistics"
                :comparison="dashboard.comparison"
                :year="scope.year"
                :compare-year="scope.compareYear"
                :filters="filters.displayed"
                :province="dashboard.province"
                @select="dashboard.select"
                @clear-province="dashboard.clearProvince"
              />
            </section>
            <nav class="tabs" role="tablist" aria-label="二级分类">
              <button
                v-for="item in scope.tabs"
                :key="item.code"
                type="button"
                role="tab"
                class="tab"
                :aria-selected="scope.activeTab(item)"
                :class="{ active: scope.activeTab(item) }"
                @click="scope.selectGroup(item.code)"
              >
                {{ item.code.startsWith("11205") ? "网络安全防护" : item.name }}
              </button>
            </nav>
            <nav v-if="scope.groupCode.startsWith('11205')" class="subtabs" aria-label="三级分类">
              <span class="subtab-label">网络安全防护：</span>
              <button
                v-for="item in scope.productTabs"
                :key="item.code"
                class="subtab"
                type="button"
                :class="{ active: scope.groupCode === item.code }"
                @click="scope.selectGroup(item.code)"
              >
                {{ item.name.split("—")[1] }}
              </button>
            </nav>
            <asset-filters
              v-model:draft="filters.draft"
              :columns="fields.filterColumns"
              :definitions="filters.definitions"
              :loading="filters.loading"
              :error="filters.error"
              :region-locked="filters.regionLocked"
              :is-change-category="scope.presentation.isChange"
              @query="filters.applyQuery"
              @reset="filters.resetQuery"
              @retry="filters.retry"
            />
            <asset-field-settings
              v-model:visible-codes="fields.visibleCodes"
              :columns="fields.columns"
              :group-name="scope.group?.name || ''"
              :collapsible-fields="scope.presentation.collapsibleFields"
              :field-settings-visible="fields.fieldSettingsVisible"
              @select-all="fields.selectAllColumns"
              @select-filters="fields.selectFilterColumns"
              @restore="fields.restoreColumns"
              @save="fields.saveColumns"
            />
            <asset-table
              v-model:page-num="table.pageNum"
              v-model:page-size="table.pageSize"
              :category="scope.category"
              :title="table.title"
              :unit="scope.group?.unit || ''"
              :columns="fields.visibleColumns"
              :rows="table.rows"
              :total="table.total"
              :institutions="table.institutions"
              :loading="table.loading"
              :export-loading="table.exportLoading"
              :field-settings-visible="fields.fieldSettingsVisible"
              @export="table.exportAll"
              @toggle-fields="fields.fieldSettingsVisible = !fields.fieldSettingsVisible"
              @sort-change="table.sortChange"
              @page-change="table.load"
              @page-size-change="table.resizePage"
            />
          </template>
        </main>
      </div>
    </div>
    <asset-detail-dialog
      v-model="detail.visible"
      :title="detail.title"
      :loading="detail.loading"
      :detail="detail.row"
      :columns="fields.columns"
    />
  </page-wrapper>
</template>

<script setup lang="ts">
  import AssetDashboard from "./AssetDashboard.vue";
  import AssetFilters from "./components/AssetFilters.vue";
  import AssetFieldSettings from "./components/AssetFieldSettings.vue";
  import AssetTable from "./components/AssetTable.vue";
  import AssetDetailDialog from "./components/AssetDetailDialog.vue";
  import { useAssetClassification } from "./hooks/useAssetClassification";
  const { initialLoading, pageError, scope, filters, fields, table, dashboard, detail } =
    useAssetClassification();
</script>

<style lang="scss" src="./styles/index.scss"></style>
<style scoped lang="scss">
  .asset-wrapper {
    height: 100%;
    min-height: 0;
    overflow: hidden;
  }

  .asset-scroll {
    height: 100%;
    width: 100%;
    min-height: 0;
    min-width: 0;
    overflow-y: scroll;
    overflow-x: hidden;
    scrollbar-gutter: stable;
    overscroll-behavior-y: contain;
    scrollbar-width: auto;
    scrollbar-color: #91a6bd #eaf0f6;

    &::-webkit-scrollbar {
      width: 12px;
    }

    &::-webkit-scrollbar-track {
      background: #eaf0f6;
    }

    &::-webkit-scrollbar-thumb {
      background: #91a6bd;
      border-radius: 7px;
      border: 3px solid #eaf0f6;
    }

    &:focus-visible {
      outline: 2px solid #3574cb;
      outline-offset: -2px;
    }
  }
</style>
