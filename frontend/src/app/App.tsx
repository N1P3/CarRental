import { Route } from 'lucide-react'
import { BookingForm } from '../features/reservations/BookingForm'

export function App() {
  return <>
    <header className="site-header">
      <div className="shell">
        <a className="brand" href="/" aria-label="StateStreet home">
          <span className="brand-mark"><Route size={21} /></span>
          <span>State<span className="brand-street">Street</span><span className="brand-dot">.</span></span>
        </a>
      </div>
    </header>

    <main>
      <section className="hero">
        <div className="shell hero-content">
          <h1>Choose your car.<br /><em>Hit the road.</em></h1>
          <p>Book a sedan, SUV or van for your next trip.</p>
        </div>
      </section>
      <BookingForm />
    </main>

    <footer className="shell site-footer">
      <a href="https://commons.wikimedia.org/wiki/File:Toyota_Supra_--_09-12-2010.jpg"
        target="_blank" rel="noreferrer">Supra photo · IFCAR</a>
    </footer>
  </>
}
