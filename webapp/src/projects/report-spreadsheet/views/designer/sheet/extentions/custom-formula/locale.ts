export const functionEnUS = {
  formulaCustom: {
    CNMONEY: {
      description: `You can add individual values, cell references or ranges or a mix of all three.`,
      abstract: `Adds its arguments`,
      links: [
        {
          title: "Instruction",
          url: "https://support.microsoft.com/en-us/office/sum-function-043e1c7d-7726-4e80-8f32-07b23e057f89",
        },
      ],
      functionParameter: {
        number1: {
          name: "number1",
          detail:
            "The first number you want to add. The number can be like 4, a cell reference like B6, or a cell range like B2:B8.",
        },
        number2: {
          name: "number2",
          detail:
            "This is the second number you want to add. You can specify up to 255 numbers in this way.",
        },
      },
    },
  },
};

export const functionZhCN = {
  formulaCustom: {
    CNMONEY: {
      aliasFunctionName: "CNMONEY",
      description: "返回人民币大写。",
      abstract: "返回人民币大写。",
      links: [],
      functionParameter: {
        number: {
          name: "数值",
          detail: "需要转换的数值型的数。",
        },
        unit: {
          name: "单位",
          detail:
            '单位，"s","b","q","w","sw","bw","qw","y","sy","by","qy","wy"分别代表“拾”，“佰”，“仟”，“万”，“拾万”，“佰万”，“仟万”，“亿”，“拾亿”，“佰亿”，“仟亿”，“万亿”。',
        },
      },
    },
  },
};
