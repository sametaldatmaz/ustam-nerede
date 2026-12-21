import { createBrowserRouter, RouterProvider } from 'react-router-dom'
import ProtectedRoute from './components/auth/ProtectedRoute'
import { AuthProvider } from './context/AuthContext'
import { ToastProvider } from './context/ToastContext'
import MainLayout from './layouts/MainLayout'
import AdminPage from './pages/AdminPage'
import BookingPage from './pages/BookingPage'
import CategoriesPage from './pages/CategoriesPage'
import HomePage from './pages/HomePage'
import InfoPage from './pages/InfoPage'
import LoginPage from './pages/LoginPage'
import MyBookingsPage from './pages/MyBookingsPage'
import NotFoundPage from './pages/NotFoundPage'
import PaymentPage from './pages/PaymentPage'
import PaymentResultPage from './pages/PaymentResultPage'
import ProviderDetailPage from './pages/ProviderDetailPage'
import ProviderPanelPage from './pages/ProviderPanelPage'
import ProvidersPage from './pages/ProvidersPage'
import RegisterPage from './pages/RegisterPage'
import { PATHS } from './utils/paths'

const router = createBrowserRouter([
  {
    element: <MainLayout />,
    children: [
      { path: PATHS.home, element: <HomePage /> },
      { path: PATHS.categories, element: <CategoriesPage /> },
      { path: PATHS.providers, element: <ProvidersPage /> },
      { path: `${PATHS.providers}/:id`, element: <ProviderDetailPage /> },
      { path: PATHS.login, element: <LoginPage /> },
      { path: PATHS.register, element: <RegisterPage /> },
      // Korumalı sayfalar: rol denetimi backend'de de yapılır.
      {
        path: '/randevu/:providerId',
        element: (
          <ProtectedRoute roles={['CUSTOMER']}>
            <BookingPage />
          </ProtectedRoute>
        ),
      },
      {
        path: PATHS.myBookings,
        element: (
          <ProtectedRoute roles={['CUSTOMER']}>
            <MyBookingsPage />
          </ProtectedRoute>
        ),
      },
      {
        path: '/odeme/:bookingId',
        element: (
          <ProtectedRoute roles={['CUSTOMER']}>
            <PaymentPage />
          </ProtectedRoute>
        ),
      },
      // Herkese açık: mobil uygulamadan ödeyen müşteri tarayıcıda oturum açmamış olabilir.
      { path: PATHS.paymentResult, element: <PaymentResultPage /> },
      {
        path: PATHS.providerPanel,
        element: (
          <ProtectedRoute roles={['PROVIDER']}>
            <ProviderPanelPage />
          </ProtectedRoute>
        ),
      },
      {
        path: PATHS.admin,
        element: (
          <ProtectedRoute roles={['ADMIN']}>
            <AdminPage />
          </ProtectedRoute>
        ),
      },
      { path: PATHS.about, element: <InfoPage page="about" /> },
      { path: PATHS.contact, element: <InfoPage page="contact" /> },
      { path: PATHS.terms, element: <InfoPage page="terms" /> },
      { path: PATHS.privacy, element: <InfoPage page="privacy" /> },
      { path: '*', element: <NotFoundPage /> },
    ],
  },
])

export default function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <RouterProvider router={router} />
      </AuthProvider>
    </ToastProvider>
  )
}
