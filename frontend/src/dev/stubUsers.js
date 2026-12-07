const STORAGE_KEY = 'ekolagja-dev-user'

export const STUB_USERS = [
  { key: 'resident-1', id: 1, role: 'RESIDENT', name: 'Arta Krasniqi' },
  { key: 'resident-2', id: 2, role: 'RESIDENT', name: 'Driton Berisha' },
  { key: 'official-1', id: 11, role: 'OFFICIAL', departmentId: 1, name: 'Besnik Shala' },
  { key: 'official-2', id: 21, role: 'OFFICIAL', departmentId: 2, name: 'Mimoza Kelmendi' },
  { key: 'official-3', id: 31, role: 'OFFICIAL', departmentId: 3, name: 'Agron Dervishi' },
  { key: 'administrator', id: 90, role: 'ADMINISTRATOR' },
  { key: 'visitor', role: null },
]

function userFromEnvironment() {
  const { VITE_STUB_USER_ID: id, VITE_STUB_ROLE: role, VITE_STUB_DEPARTMENT_ID: departmentId } = import.meta.env
  if (!id && !role) return null
  return { key: 'environment', id: Number(id ?? 1), role: role ?? 'RESIDENT', departmentId: departmentId && Number(departmentId) }
}

export function readStubUser() {
  let saved = null
  try {
    saved = localStorage.getItem(STORAGE_KEY)
  } catch {}
  return STUB_USERS.find((user) => user.key === saved) ?? userFromEnvironment() ?? STUB_USERS[0]
}

export function saveStubUser(key) {
  try {
    localStorage.setItem(STORAGE_KEY, key)
  } catch {}
}

export function stubHeaders(user) {
  if (!user.role) return {}
  const headers = { 'X-Stub-User-Id': String(user.id), 'X-Stub-Role': user.role }
  if (user.departmentId) headers['X-Stub-Department-Id'] = String(user.departmentId)
  return headers
}
