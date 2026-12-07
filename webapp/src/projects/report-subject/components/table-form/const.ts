export const __internal_id = "_k_idx";

export const __processNewData = (data, index) => {
  data[__internal_id] = `${+new Date()}_${Math.random()}_${index}`;

  return data;
};

export const initData = (data, childrenKey) => {
  data?.forEach((item, index) => {
    __processNewData(item, index);

    if (Array.isArray(item?.[childrenKey])) {
      initData(item?.[childrenKey], childrenKey);
    }
  });

  return data;
};
