export function greetingAt(time: string): string {
  if (time >= '06:00' && time < '12:00') return 'Buenos días';
  return time >= '12:00' && time < '20:00' ? 'Buenas tardes' : 'Buenas noches';
}
