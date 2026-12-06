const DAY = 86_400_000
const RENTAL_ZONE = 'Europe/Warsaw'

type LocalTime = { date: string; time: string; offset: string }

const clock = new Intl.DateTimeFormat('en-GB', {
  timeZone: RENTAL_ZONE, year: 'numeric', month: '2-digit', day: '2-digit',
  hour: '2-digit', minute: '2-digit', hourCycle: 'h23', timeZoneName: 'longOffset',
})

function localTime(instant: Date): LocalTime {
  const parts = Object.fromEntries(clock.formatToParts(instant).map(({ type, value }) => [type, value]))
  return { date: `${parts.year}-${parts.month}-${parts.day}`, time: `${parts.hour}:${parts.minute}`,
    offset: parts.timeZoneName.replace(/^GMT/, '') }
}

export function initialPickup(): LocalTime {
  const today = localTime(new Date()).date
  const tomorrow = new Date(Date.parse(`${today}T00:00:00Z`) + DAY).toISOString().slice(0, 10)
  return { date: tomorrow, time: '10:00', offset: '' }
}

export function possibleOffsets({ date, time }: LocalTime): string[] {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(date) || !/^([01]\d|2[0-3]):[0-5]\d$/.test(time)) return []
  const text = `${date}T${time}:00`
  const reference = Date.parse(`${text}Z`)
  if (!Number.isFinite(reference)) return []
  const nearby = [-DAY, 0, DAY].map((shift) => localTime(new Date(reference + shift)).offset)
  return [...new Set(nearby)].filter((offset) => {
    const observed = localTime(new Date(text + offset))
    return observed.date === date && observed.time === time
  })
}

export function pickupTimestamp(pickup: LocalTime): string {
  const offsets = possibleOffsets(pickup)
  if (offsets.length === 0) throw new Error('Enter a valid pickup date and time in Europe/Warsaw.')
  const offset = offsets.length === 1 ? offsets[0] : pickup.offset
  if (!offsets.includes(offset)) throw new Error('Choose a UTC offset for the repeated pickup time.')
  return `${pickup.date}T${pickup.time}:00${offset}`
}

const dateTimeFormat = new Intl.DateTimeFormat('en-GB', {
  timeZone: RENTAL_ZONE, day: 'numeric', month: 'long', year: 'numeric', hour: '2-digit', minute: '2-digit',
  timeZoneName: 'shortOffset',
})

export function formatDateTime(value: string) {
  return dateTimeFormat.format(new Date(value))
}
