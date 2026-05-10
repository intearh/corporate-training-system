export type PortalUserProfile = {
  id: number
  username: string
  realName: string
  phone: string
  pic: string
  avatar: string
}

export function buildPortalUserProfile(
  payload: any,
  fallback: Partial<PortalUserProfile> = {},
): PortalUserProfile {
  const user = payload?.user || payload?.data || payload || {}

  return {
    id: Number(user.userId || user.id || fallback.id || 0),
    username: user.userName || user.username || fallback.username || '',
    realName: user.nickName || user.realName || fallback.realName || '',
    phone: user.phonenumber || user.phone || fallback.phone || '',
    pic: user.avatar || user.pic || fallback.pic || '',
    avatar: user.avatar || user.pic || fallback.avatar || '',
  }
}

export function syncPortalUserProfile(portalStore: any, payload: any) {
  const nextProfile = buildPortalUserProfile(payload, portalStore?.userInfo || {})
  portalStore.userInfo = nextProfile
  return nextProfile
}

export async function fetchAndSyncPortalUserProfile(userStore: any, portalStore: any) {
  const payload = await userStore.getInfo()
  return syncPortalUserProfile(portalStore, payload)
}
