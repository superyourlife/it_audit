export function convertTime(time: string) {
  const char = time.slice(-1);
  const num = parseInt(time);
  switch (char) {
    case "s":
      return num * 1000;
    case "m":
      return num * 60 * 1000;
    case "h":
      return num * 60 * 60 * 1000;
    default:
      return num;
  }
}
