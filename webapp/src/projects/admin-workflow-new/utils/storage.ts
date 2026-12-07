
export function sessionStorageSetItem(key, value) {
  try {
    value = typeof value === 'string' ? value : JSON.stringify(value)
  } catch (error) {
    console.warn(error)
    value = ""    
  }
  sessionStorage.setItem(key, value)
}

export function sessionStorageGetItem(key) {
  let value = sessionStorage.getItem(key)
  try {
    value = JSON.parse(value)
  } catch (error) {
    console.warn(error)
  }
  return value
}

export function clearSessionStorageItem(key) {
  sessionStorage.removeItem(key)
}