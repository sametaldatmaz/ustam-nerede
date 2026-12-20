import { Alert, Platform } from 'react-native'

/** Onay penceresi: telefonda native Alert, web önizlemede window.confirm. */
export default function confirmAction({ title, message, confirmText = 'Tamam', cancelText = 'Vazgeç', destructive = false, onConfirm }) {
  if (Platform.OS === 'web') {
    // eslint-disable-next-line no-alert
    if (window.confirm(`${title}\n\n${message}`)) onConfirm()
    return
  }
  Alert.alert(title, message, [
    { text: cancelText, style: 'cancel' },
    { text: confirmText, style: destructive ? 'destructive' : 'default', onPress: onConfirm },
  ])
}
