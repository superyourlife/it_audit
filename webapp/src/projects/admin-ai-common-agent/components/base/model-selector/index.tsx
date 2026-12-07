import { defineComponent, ref, watch, computed } from "vue";
import {
  ElPopover,
  ElSelect,
  ElOption,
  ElSlider,
  ElInputNumber,
  ElDivider,
  ElTooltip,
} from "element-plus";
import { useConversationStoreWithOut } from "../../../store/conversation";
import "./index.scss";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { INTERNAL_COMPONENT_TYPE } from "@/projects/admin-ai-common-agent/types/internal-components";
import LightLogo from "@/projects/admin-ai-common-agent/images/lightlogo.svg";
/**
 * 模型配置数据结构
 * 参数根据模型是否支持配置来决定是否有对应的key
 */
export interface ModelConfig {
  modelId: string;
  temperature?: number;
  topP?: number;
  maxTokens?: number;
}

/**
 * 模型选项
 */
interface ModelOption {
  value: string;
  label: string;
  temperatureEnabled?: boolean;
  topPEnabled?: boolean;
  maxTokensEnabled?: boolean;
}

/**
 * 参数默认值常量
 */
const DEFAULT_VALUES = {
  temperature: 0.7,
  topP: 0.95,
  maxTokens: 8192,
} as const;

/**
 * 模型选择器组件
 */
export default defineComponent({
  name: "ModelSelector",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();
    const popoverVisible = ref(false);

    /**
     * 模型选项列表，从 agentStore 的 modelSelectorConfig.modelList 获取
     */
    const modelOptions = computed<ModelOption[]>(() => {
      const modelSelectorConfig = agentStore.getMetaByType(INTERNAL_COMPONENT_TYPE.modelSelector);
      const modelList = modelSelectorConfig?.modelList || [];

      return modelList.map((model) => ({
        value: model.modelId,
        label: model.name,
        temperatureEnabled: model.temperatureEnabled ?? true,
        topPEnabled: model.topPEnabled ?? false,
        maxTokensEnabled: model.maxTokensEnabled ?? false,
      }));
    });

    /**
     * 根据模型ID查找模型选项
     */
    const findModelById = (modelId: string): ModelOption | undefined => {
      return modelOptions.value.find((m) => m.value === modelId);
    };

    /**
     * 根据模型支持情况构建配置对象
     * @param modelId 模型ID
     * @param existingConfig 已存在的配置（可选），用于保留已有值
     * @returns 根据模型支持情况构建的配置对象
     */
    const buildConfigByModel = (
      modelId: string,
      existingConfig?: Partial<ModelConfig>,
    ): ModelConfig => {
      const config: ModelConfig = {
        modelId,
      };

      const model = findModelById(modelId);
      if (!model) {
        return config;
      }

      // 根据模型是否支持配置来决定是否包含对应的key
      if (model.temperatureEnabled) {
        config.temperature = existingConfig?.temperature ?? DEFAULT_VALUES.temperature;
      }
      if (model.topPEnabled) {
        config.topP = existingConfig?.topP ?? DEFAULT_VALUES.topP;
      }
      if (model.maxTokensEnabled) {
        config.maxTokens = existingConfig?.maxTokens ?? DEFAULT_VALUES.maxTokens;
      }

      return config;
    };

    /**
     * 获取默认配置，根据模型是否支持配置来确定是否有对应的key
     * @param modelId 可选的模型ID，如果不提供则返回最小配置
     */
    const getDefaultConfig = (modelId?: string): ModelConfig => {
      if (!modelId) {
        return { modelId: "" };
      }
      return buildConfigByModel(modelId);
    };

    /**
     * 从 store 获取配置或使用默认配置
     * 根据模型是否支持配置来过滤参数
     */
    const getConfigFromStore = (): ModelConfig => {
      const storeValue = conversationStore.modelSelector;
      if (storeValue && typeof storeValue === "object" && "modelId" in storeValue) {
        const modelConfig = storeValue as ModelConfig;
        const modelId = modelConfig.modelId || "";
        if (!modelId) {
          return getDefaultConfig();
        }
        return buildConfigByModel(modelId, modelConfig);
      }
      return getDefaultConfig();
    };

    const config = ref<ModelConfig>(getConfigFromStore());

    /**
     * 当前选中的模型对象
     */
    const currentModel = computed(() => {
      return modelOptions.value.find((m) => m.value === config.value.modelId);
    });

    /**
     * 参数是否启用，从当前选中的模型配置中获取
     */
    const temperatureEnabled = computed(() => currentModel.value?.temperatureEnabled ?? true);
    const topPEnabled = computed(() => currentModel.value?.topPEnabled ?? false);
    const maxTokensEnabled = computed(() => currentModel.value?.maxTokensEnabled ?? false);

    /**
     * 当前选中的模型显示名称
     */
    const selectedModelLabel = computed(() => {
      return currentModel.value?.label || "请选择模型";
    });

    /**
     * 更新配置并保存到 store
     */
    const updateConfig = () => {
      conversationStore.setModelSelector({ ...config.value });
    };

    /**
     * 设置默认模型（选中第一项）
     */
    const setDefaultModel = () => {
      if (!config.value.modelId && modelOptions.value.length > 0) {
        config.value.modelId = modelOptions.value[0].value;
        updateConfig();
      }
    };

    /**
     * 监听 store 中 modelSelector 的变化
     * 根据模型是否支持配置来过滤参数
     */
    watch(
      () => conversationStore.modelSelector,
      (newValue) => {
        if (newValue && typeof newValue === "object" && "modelId" in newValue) {
          const modelConfig = newValue as ModelConfig;
          const modelId = modelConfig.modelId || "";
          if (!modelId) {
            config.value = getDefaultConfig();
            return;
          }
          config.value = buildConfigByModel(modelId, modelConfig);
        } else {
          config.value = getDefaultConfig();
        }
      },
      { deep: true },
    );

    /**
     * 监听 modelOptions 变化，当模型列表加载完成且未选中模型时，自动选中第一项
     */
    watch(
      () => modelOptions.value,
      () => {
        setDefaultModel();
      },
      { immediate: true },
    );

    /**
     * 处理模型选择变化
     * 切换模型时，根据新模型的支持情况更新配置
     */
    const handleModelChange = (value: string) => {
      // 保留当前配置的值，根据新模型的支持情况更新
      config.value = buildConfigByModel(value, config.value);
      updateConfig();
    };

    /**
     * 处理温度变化
     */
    const handleTemperatureChange = (value: number) => {
      config.value.temperature = value;
      updateConfig();
    };

    /**
     * 处理 Top P 变化
     */
    const handleTopPChange = (value: number) => {
      config.value.topP = value;
      updateConfig();
    };

    /**
     * 处理最大标记变化
     */
    const handleMaxTokensChange = (value: number) => {
      config.value.maxTokens = value;
      updateConfig();
    };

    /**
     * 渲染参数配置项
     */
    const renderParameterItem = (
      label: string,
      value: number,
      min: number,
      max: number,
      step: number,
      onChange: (val: number) => void,
      tooltip?: string,
    ) => {
      return (
        <div class="parameter-item">
          <div class="parameter-header">
            <div class="parameter-label-wrapper">
              <span class="parameter-label">{label}</span>
              {tooltip && (
                <ElTooltip content={tooltip} placement="top" effect="dark" {...({} as any)}>
                  {{
                    default: () => (
                      <div class="parameter-help">
                        <svg
                          width="12"
                          height="12"
                          viewBox="0 0 14 14"
                          fill="none"
                          xmlns="http://www.w3.org/2000/svg"
                        >
                          <circle
                            cx="7"
                            cy="7"
                            r="6"
                            stroke="currentColor"
                            stroke-width="1.2"
                            fill="none"
                          />
                          <path
                            d="M7 5.5C7 5.5 7 4.5 6 4.5C5 4.5 5 5.5 5 5.5"
                            stroke="currentColor"
                            stroke-width="1.2"
                            stroke-linecap="round"
                          />
                          <path
                            d="M7 7L7 9.5"
                            stroke="currentColor"
                            stroke-width="1.2"
                            stroke-linecap="round"
                          />
                        </svg>
                      </div>
                    ),
                  }}
                </ElTooltip>
              )}
            </div>
          </div>
          <div class="parameter-controls">
            <ElSlider
              modelValue={value}
              min={min}
              max={max}
              step={step}
              onUpdate:modelValue={onChange}
              class="parameter-slider"
              {...({} as any)}
            />
            <ElInputNumber
              modelValue={value}
              min={min}
              max={max}
              step={step}
              onUpdate:modelValue={onChange}
              class="parameter-input"
              size="small"
              controls-position="right"
              {...({} as any)}
            />
          </div>
        </div>
      );
    };

    return () => {
      return (
        <ElPopover
          v-model:visible={popoverVisible.value}
          placement="bottom-start"
          width={320}
          trigger="click"
          popper-class="model-selector-popover"
          {...({} as any)}
        >
          {{
            reference: () => (
              <div class="model-selector-trigger">
                <div class="model-icon">
                  <img src={LightLogo} style={{ width: "16px", height: "16px" }} />
                </div>
                <span class="model-name">{selectedModelLabel.value}</span>
                <span class="model-tag">CHAT</span>
                <div class="dropdown-icon">
                  <svg
                    width="10"
                    height="10"
                    viewBox="0 0 12 12"
                    fill="none"
                    xmlns="http://www.w3.org/2000/svg"
                  >
                    <path
                      d="M3 4.5L6 7.5L9 4.5"
                      stroke="currentColor"
                      stroke-width="1.5"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                    />
                  </svg>
                </div>
              </div>
            ),
            default: () => (
              <div class="model-selector-panel">
                {/* 模型选择区域 */}
                <div class="model-section">
                  <div class="section-title">模型</div>
                  <ElSelect
                    modelValue={config.value.modelId}
                    placeholder="请选择模型"
                    onUpdate:modelValue={handleModelChange}
                    class="model-select"
                    size="small"
                    teleported={false}
                    {...({} as any)}
                  >
                    {modelOptions.value.map((option) => (
                      <ElOption key={option.value} label={option.label} value={option.value} />
                    ))}
                  </ElSelect>
                </div>

                <ElDivider />

                {/* 参数配置区域 */}
                <div class="parameters-section">
                  <div class="section-title">参数</div>

                  {/* 温度配置 */}
                  {temperatureEnabled.value &&
                    renderParameterItem(
                      "温度",
                      config.value.temperature ?? DEFAULT_VALUES.temperature,
                      0,
                      2,
                      0.1,
                      handleTemperatureChange,
                      "控制输出的随机性，值越高输出越随机",
                    )}

                  {/* Top P 配置 */}
                  {topPEnabled.value &&
                    renderParameterItem(
                      "Top P",
                      config.value.topP ?? DEFAULT_VALUES.topP,
                      0,
                      1,
                      0.01,
                      handleTopPChange,
                      "控制输出的多样性，值越高输出越多样",
                    )}

                  {/* 最大标记配置 */}
                  {maxTokensEnabled.value &&
                    renderParameterItem(
                      "最大标记",
                      config.value.maxTokens ?? DEFAULT_VALUES.maxTokens,
                      1,
                      32768,
                      1,
                      handleMaxTokensChange,
                      "控制生成的最大token数量",
                    )}
                </div>
              </div>
            ),
          }}
        </ElPopover>
      );
    };
  },
});
