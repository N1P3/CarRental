import { CalendarDays, CarFront, Check, Clock3, Timer } from 'lucide-react'
import { useState } from 'react'
import type { FormEvent } from 'react'
import { formatDateTime, initialPickup, pickupTimestamp, possibleOffsets } from '../../shared/rental/dates'
import { reserveCar } from './api'
import type { CarType, Reservation } from './api'

const categories = { SEDAN: 'Sedan', SUV: 'SUV', VAN: 'Van' } satisfies Record<CarType, string>

export function BookingForm() {
  const [type, setType] = useState<CarType>('SEDAN')
  const [pickup, setPickup] = useState(initialPickup)
  const [rentalDays, setRentalDays] = useState('2')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [reservation, setReservation] = useState<Reservation | null>(null)
  const offsets = possibleOffsets(pickup)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (busy) return
    setBusy(true)
    setError(null)
    setReservation(null)
    try {
      const startAt = pickupTimestamp(pickup)
      setReservation(await reserveCar({ carType: type, startAt, rentalDays: Number(rentalDays) }))
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : 'Could not complete the reservation.')
    } finally {
      setBusy(false)
    }
  }

  return <section className="shell booking" aria-labelledby="booking-title">
    <div className="booking-panel">
      <div className="booking-heading">
        <h2 id="booking-title">Book a car</h2>
        <p>Pickup and return times are shown in Europe/Warsaw.</p>
      </div>
      <form aria-label="Car reservation" aria-busy={busy} onSubmit={(event) => void submit(event)}>
        <fieldset className="booking-fields" disabled={busy}>
          <label><span><CarFront size={17} /> Car type</span>
            <select value={type} onChange={(event) => setType(event.target.value as CarType)}>
              {Object.entries(categories).map(([value, name]) => <option key={value} value={value}>{name}</option>)}
            </select>
          </label>
          <label><span><CalendarDays size={17} /> Pickup date</span>
            <input type="date" required value={pickup.date}
              onChange={(event) => setPickup({ ...pickup, date: event.target.value, offset: '' })} />
          </label>
          <label><span><Clock3 size={17} /> Pickup time</span>
            <input type="time" required value={pickup.time}
              onChange={(event) => setPickup({ ...pickup, time: event.target.value, offset: '' })} />
          </label>
          <label><span><Timer size={17} /> Rental days</span>
            <input type="number" min={1} step={1} required value={rentalDays}
              onChange={(event) => setRentalDays(event.target.value)} />
          </label>
          {offsets.length > 1 && <label className="offset-field"><span>Pickup UTC offset</span>
            <select value={pickup.offset} required onChange={(event) => setPickup({ ...pickup, offset: event.target.value })}>
              <option value="">Select UTC offset</option>
              {offsets.map((offset) => <option key={offset} value={offset}>UTC{offset}</option>)}
            </select>
          </label>}
          <button type="submit">{busy ? 'Booking…' : 'Reserve car'}</button>
        </fieldset>
      </form>
      {error && <p className="notice" role="alert">{error}</p>}
    </div>

    {reservation && <div className="confirmation" role="status" aria-label="Reservation confirmation">
      <div className="confirmation-title"><Check size={24} /><div>
        <h2>Reservation confirmed</h2>
        <p>{categories[reservation.carType]}</p>
      </div></div>
      <dl>
        <div><dt>Pickup</dt><dd>{formatDateTime(reservation.startAt)}</dd></div>
        <div><dt>Return</dt><dd>{formatDateTime(reservation.endAt)}</dd></div>
        <div className="reference"><dt>Reservation number</dt><dd><code>{reservation.reservationId}</code></dd></div>
      </dl>
    </div>}
  </section>
}
