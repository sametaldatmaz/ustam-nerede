import { Outlet } from 'react-router-dom'
import Footer from '../components/layout/Footer'
import Navbar from '../components/layout/Navbar'
import ScrollManager from '../components/layout/ScrollManager'

// Tüm sayfaların ortak iskeleti: sabit üst menü, sayfa içeriği ve footer.
export default function MainLayout() {
  return (
    <>
      <ScrollManager />
      <Navbar />
      <Outlet />
      <Footer />
    </>
  )
}
