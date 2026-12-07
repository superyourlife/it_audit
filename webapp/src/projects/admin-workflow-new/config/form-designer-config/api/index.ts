import { useBusinessApi } from "./business";
export const useAPI = () => {
  return {
    ...useBusinessApi(),
  };
};
