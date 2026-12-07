export const ModeMap = {
  second: {
    label: '秒',
    appointEnd: 60
  },
  minute: {
    label: '分钟',
    appointEnd: 60
  },
  hour: {
    label: '小时',
    appointEnd: 24
  },
  day: {
    label: '天',
    appointEnd: 32,
    appointStart: 1
  },
  week: {
    label: '周',
    appointEnd: 8,
    appointStart: 1
  },
  month: {
    label: '月',
    appointEnd: 13,
    appointStart: 1
  },
  year: {
    label: '年'
  }
}

export const weekOpts = {
  zeroBase: [
    {
        label: '星期日',
        value: 0,
      },
      {
        label: '星期一',
        value: 1,
      },
      {
        label: '星期二',
        value: 2,
      },
      {
        label: '星期三',
        value: 3,
      },
      {
        label: '星期四',
        value: 4,
      },
      {
        label: '星期五',
        value: 5,
      },
      {
        label: '星期六',
        value: 6,
      },
  ],
  oneBase: [
    {
        label: '星期天',
        value: 1,
      },
      {
        label: '星期一',
        value: 2,
      },
      {
        label: '星期二',
        value: 3,
      },
      {
        label: '星期三',
        value: 4,
      },
      {
        label: '星期四',
        value: 5,
      },
      {
        label: '星期五',
        value: 6,
      },
      {
        label: '星期六',
        value: 7,
      },
  ]
}