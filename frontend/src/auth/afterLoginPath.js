export function afterLoginPath(location) {
  const from = location.state?.from
  return typeof from === 'string' && from.startsWith('/') && !from.startsWith('//') ? from : '/'
}
