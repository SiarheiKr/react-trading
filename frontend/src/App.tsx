import { FormEvent, useEffect, useMemo, useState } from 'react'

type Booking = {
  bookingId: string
  bookedAt: string
  confirmationMessageType: string
  confirmationMessage: string
  order: {
    messageType: string
    senderReference: string
    isin: string
    quantity: string
    settlementDate: string
    direction: string
  }
}

const sampleMessage = `{1:F01CLIENTBICXXXX0000000000}
{2:I540SETTLBANKXXXXN}
{4:
:20:REF-0001
:35B:ISIN US0378331005
:36B::SETT//UNIT/120
:98A::SETT//20261031
:97A::SAFE//ACC-001
:95P::PSET//DTCYUS33
-}`

export function App() {
  const [swiftMessage, setSwiftMessage] = useState(sampleMessage)
  const [bookings, setBookings] = useState<Booking[]>([])
  const [status, setStatus] = useState<string>('')

  async function loadBookings() {
    const response = await fetch('/api/settlements')
    if (!response.ok) throw new Error('Failed to load bookings')
    const data: Booking[] = await response.json()
    setBookings(data)
  }

  useEffect(() => {
    loadBookings().catch((error) => setStatus(error.message))
  }, [])

  const latestConfirmation = useMemo(() => bookings[0]?.confirmationMessage ?? '', [bookings])

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setStatus('Processing...')

    const response = await fetch('/api/settlements/swift', {
      method: 'POST',
      headers: {
        'Content-Type': 'text/plain',
      },
      body: swiftMessage,
    })

    if (!response.ok) {
      const error = await response.text()
      setStatus(`Booking failed: ${error}`)
      return
    }

    setStatus('Booked and confirmation generated.')
    await loadBookings()
  }

  return (
    <main className="container">
      <h1>Securities Settlement Platform</h1>
      <p>Submit MT540-MT543 settlement instructions and receive generated settlement confirmations.</p>

      <form onSubmit={onSubmit}>
        <label htmlFor="swift">SWIFT settlement instruction</label>
        <textarea
          id="swift"
          value={swiftMessage}
          onChange={(event) => setSwiftMessage(event.target.value)}
          rows={14}
        />
        <button type="submit">Book settlement</button>
      </form>

      <section>
        <h2>Status</h2>
        <p>{status || 'Idle'}</p>
      </section>

      <section>
        <h2>Latest confirmation message</h2>
        <pre>{latestConfirmation || 'No confirmations yet.'}</pre>
      </section>

      <section>
        <h2>Booked settlements</h2>
        <table>
          <thead>
            <tr>
              <th>Booked At</th>
              <th>Order Type</th>
              <th>Reference</th>
              <th>ISIN</th>
              <th>Quantity</th>
              <th>Direction</th>
              <th>Confirmation</th>
            </tr>
          </thead>
          <tbody>
            {bookings.map((booking) => (
              <tr key={booking.bookingId}>
                <td>{new Date(booking.bookedAt).toLocaleString()}</td>
                <td>{booking.order.messageType}</td>
                <td>{booking.order.senderReference}</td>
                <td>{booking.order.isin}</td>
                <td>{booking.order.quantity}</td>
                <td>{booking.order.direction}</td>
                <td>{booking.confirmationMessageType}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </main>
  )
}
