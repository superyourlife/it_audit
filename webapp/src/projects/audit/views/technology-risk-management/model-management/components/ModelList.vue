<template>
  <div class="model-list">
    <header class="page-header">
      <div><h2>模型管理</h2><p>配置进入最新草稿；模型列表展示当前执行状态</p></div>
      <div class="header-actions"><kui-button type="primary" @click="emit('open', 'editor', '')">＋ 新建模型</kui-button></div>
    </header>
    <section class="query-bar">
      <kui-input v-model="form.keyword" clearable placeholder="模型名称/编码" />
      <kui-select v-model="form.status" clearable placeholder="全部状态">
        <kui-option label="全部状态" value="ALL" />
        <kui-option label="草稿" value="DRAFT" />
        <kui-option label="已生效" value="ACTIVE" />
      </kui-select>
      <kui-button type="primary" @click="submitQuery">查询</kui-button>
      <kui-button @click="resetQuery">重置</kui-button>
    </section>
    <section v-loading="loading" class="table-panel">
      <kui-table v-if="models.length" :data="models">
        <kui-table-column label="模型名称" min-width="220"><template #default="{ row }"><strong>{{ row.name }}</strong><small>{{ row.code }}</small></template></kui-table-column>
        <kui-table-column prop="domainName" label="所属领域" min-width="160" />
        <kui-table-column prop="version" label="生效版本" width="100" />
        <kui-table-column prop="strategy" label="默认时间策略" min-width="140" />
        <kui-table-column label="模型状态" width="100"><template #default="{ row }"><kui-tag :type="row.status === '已生效' ? 'success' : 'warning'">{{ row.status }}</kui-tag></template></kui-table-column>
        <kui-table-column label="执行状态" width="130"><template #default="{ row }"><span :class="{ running: row.execution.startsWith('运行中') }">{{ row.execution }}</span></template></kui-table-column>
        <kui-table-column label="操作" width="420"><template #default="{ row }"><kui-button type="text" @click="emit('open','editor',row.id,row.domainId)">配置</kui-button><kui-button type="text" @click="emit('versions',row.id)">版本管理</kui-button><kui-button type="text" :disabled="row.status==='草稿'" @click="emit('open','manual',row.id,row.domainId)">手动执行</kui-button><kui-button type="text" @click="emit('open','schedule',row.id,row.domainId)">定时任务</kui-button><kui-button type="text" @click="emit('open','batches',row.id,row.domainId)">运行结果</kui-button></template></kui-table-column>
      </kui-table>
      <kui-empty v-else-if="!loading" description="当前领域暂无模型" />
    </section>
  </div>
</template>
<script setup lang="ts">
import { reactive } from 'vue';
import type { RiskModel } from '../types';
defineProps<{ models: RiskModel[]; loading: boolean }>();
const emit=defineEmits<{open:[view:'editor'|'manual'|'schedule'|'batches',id:string,domainId?:string];versions:[modelId:string];query:[query:{keyword?:string;status?:string}]}>();
const form=reactive({keyword:'',status:'ALL'});
function submitQuery():void { emit('query',{keyword:form.keyword.trim()||undefined,status:form.status}); }
function resetQuery():void { form.keyword='';form.status='ALL';emit('query',{status:'ALL'}); }
</script>
<style scoped>.model-list{height:100%;padding:20px;background:#f5f7fa;color:#27384c}.page-header{display:flex;align-items:center;justify-content:space-between;margin-bottom:16px}.page-header h2{margin:0;font-size:22px}.page-header p{margin:6px 0 0;color:#7c8da0}.header-actions{display:flex;gap:10px}.query-bar{display:flex;gap:12px;padding:16px;background:#fff;border-bottom:1px solid #e7edf4}.query-bar>:first-child{width:280px}.query-bar>:nth-child(2){width:180px}.table-panel{min-height:260px;padding:16px;background:#fff}.table-panel small{display:block;margin-top:4px;color:#8292a6}.running{color:#1c78c0}.running:before{content:'';display:inline-block;width:7px;height:7px;margin-right:6px;border-radius:50%;background:#1c78c0}</style>
