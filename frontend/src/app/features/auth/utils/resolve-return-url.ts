/** Only paths inside the app are accepted as `returnUrl` (no open redirect). */
export function resolveReturnUrl(returnUrl: string | undefined): string {
  return returnUrl?.startsWith('/') && !returnUrl.startsWith('//') ? returnUrl : '/';
}
