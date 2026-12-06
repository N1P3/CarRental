import * as z from 'zod/mini'
import type { components, paths } from '../../shared/api/schema'

type Request = paths['/api/v1/reservations']['post']['requestBody']['content']['application/json']
export type Reservation = components['schemas']['Reservation']
export type CarType = components['schemas']['CarType']

const reservation = z.object({
  reservationId: z.uuid(),
  carType: z.enum(['SEDAN', 'SUV', 'VAN']),
  startAt: z.iso.datetime({ offset: true }),
  endAt: z.iso.datetime({ offset: true }),
}) satisfies z.ZodMiniType<Reservation>

const problem = z.object({ detail: z.string() })

export async function reserveCar(input: Request): Promise<Reservation> {
  const response = await fetch('/api/v1/reservations', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json, application/problem+json' },
    body: JSON.stringify(input),
    signal: AbortSignal.timeout(10_000),
  }).catch(() => { throw new Error('Could not connect to the reservation service.') })

  const payload: unknown = await response.json().catch(() => null)
  if (!response.ok) {
    const failure = problem.safeParse(payload)
    throw new Error(failure.data?.detail ?? 'Could not complete the reservation.')
  }

  const result = reservation.safeParse(payload)
  if (!result.success) throw new Error('The server returned an unexpected reservation response.')
  return result.data
}
