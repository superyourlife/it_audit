<template>
  <div class="scope-selector">
    <kui-radio-group :model-value="modelValue.type" @change="changeType">
      <kui-radio-button label="CATEGORY">按对象分类选择</kui-radio-button><kui-radio-button label="SCENE">按场景选择</kui-radio-button><kui-radio-button label="ALL">全量对象</kui-radio-button>
    </kui-radio-group>
    <div v-if="modelValue.type==='CATEGORY'" class="scope-box"><kui-checkbox-group :model-value="modelValue.categoryIds" @change="changeCategories"><kui-checkbox v-for="item in categories" :key="item.id" :label="item.id">{{ item.name }}（{{ item.objectCount ?? item.objectIds?.length ?? 0 }}）</kui-checkbox></kui-checkbox-group></div>
    <div v-else-if="modelValue.type==='SCENE'" class="scope-box"><kui-checkbox-group :model-value="modelValue.sceneIds" @change="changeScenes"><kui-checkbox v-for="item in scenes" :key="item.id" :label="item.id">{{ item.name }}（{{ item.objectCount ?? item.objectIds?.length ?? 0 }}）</kui-checkbox></kui-checkbox-group></div>
    <kui-alert v-else type="info" :closable="false">全量对象：{{ totalObjectCount }} 个对象，执行时对领域下全部对象评估。</kui-alert>
    <p>{{ summaryText }}</p>
  </div>
</template>
  <script setup lang="ts">
import { computed } from 'vue';
import type { TechRiskResourceOption, TechRiskRunScope, TechRiskRunScopeType, TechRiskSceneOption } from '../types';import { normalizeObjectScope } from '../object-scope';
const props=defineProps<{modelValue:TechRiskRunScope;categories:TechRiskResourceOption[];scenes:TechRiskSceneOption[];totalObjectCount:number}>();const emit=defineEmits<{ 'update:modelValue':[value:TechRiskRunScope] }>();
const summaryText=computed(()=>props.modelValue.type==='ALL'?`全量对象，预计执行 ${props.modelValue.objectCount} 个对象。`:props.modelValue.type==='SCENE'?`已选 ${props.modelValue.sceneIds.length} 个场景，预计执行 ${props.modelValue.objectCount} 个对象。`:`已选 ${props.modelValue.categoryIds.length} 个对象分类，预计执行 ${props.modelValue.objectCount} 个对象。`);
function publish(type:TechRiskRunScopeType,categories:string[],scenes:string[]):void{emit('update:modelValue',normalizeObjectScope(type,categories,scenes,props.scenes,props.totalObjectCount,props.categories));}
function changeType(type:TechRiskRunScopeType):void{publish(type,[],[]);}function changeCategories(ids:string[]):void{publish('CATEGORY',ids,[]);}function changeScenes(ids:string[]):void{publish('SCENE',[],ids);}
</script>
<style scoped>.scope-selector{display:grid;gap:12px}.scope-box{padding:14px;border:1px solid #dfe7ef;border-radius:4px;background:#fafcff}.scope-box :deep(.kui-checkbox){margin:5px 24px 5px 0}.scope-selector p{margin:0;color:#7b8da0}</style>
