import { Navigate, redirect, type RouteObject } from 'react-router-dom'
import GuesthouseDetailPage from '../modules/accommodation/pages/GuesthouseDetailPage'
import GuesthouseListPage from '../modules/accommodation/pages/GuesthouseListPage'
import AdminBookingDetail from '../modules/admin/bookings/AdminBookingDetail'
import AdminBookingQueue from '../modules/admin/bookings/AdminBookingQueue'
import AdminLoginPage from '../modules/admin/auth/AdminLoginPage'
import AdminGuesthouseContentEditor from '../modules/admin/content/AdminGuesthouseContentEditor'
import AdminTourismPage from '../modules/admin/tourism/AdminTourismPage'
import ProtectedAdminRoute from '../modules/admin/auth/ProtectedAdminRoute'
import AdminShell from '../modules/admin/layout/AdminShell'
import BookingPage from '../modules/booking/pages/BookingPage'
import BookingManagementPage from '../modules/booking/pages/BookingManagementPage'
import BookingRequestSuccessPage from '../modules/booking/pages/BookingRequestSuccessPage'
import TourismMapPage from '../modules/tourism/pages/TourismMapPage'
import { readPreferredLanguage } from '../i18n/languages'
import ApplicationErrorPage from './ApplicationErrorPage'
import LanguageLayout from './LanguageLayout'
import NotFoundPage from './NotFoundPage'

export const appRoutes: RouteObject[] = [
  {
    path: '/admin',
    element: <Navigate replace to="/admin/login" />,
  },
  {
    path: '/admin/login',
    element: <AdminLoginPage />,
    errorElement: <ApplicationErrorPage />,
  },
  {
    path: '/admin',
    element: <ProtectedAdminRoute />,
    errorElement: <ApplicationErrorPage />,
    children: [
      {
        element: <AdminShell />,
        children: [
          {
            index: true,
            element: <Navigate replace to="/admin/bookings" />,
          },
          {
            path: 'bookings',
            element: <AdminBookingQueue />,
          },
          {
            path: 'bookings/:bookingId',
            element: <AdminBookingDetail />,
          },
          {
            path: 'content',
            element: <AdminGuesthouseContentEditor />,
          },
          {
            path: 'tourism',
            element: <AdminTourismPage />,
          },
        ],
      },
    ],
  },
  {
    path: '/',
    element: <></>,
    loader: () => redirect(`/${readPreferredLanguage()}`),
    errorElement: <ApplicationErrorPage />,
  },
  {
    path: '/:lang',
    element: <LanguageLayout />,
    errorElement: <ApplicationErrorPage />,
    children: [
      {
        index: true,
        element: <GuesthouseListPage />,
      },
      {
        path: 'guesthouses/:slug',
        element: <GuesthouseDetailPage />,
      },
      {
        path: 'booking',
        element: <BookingPage />,
      },
      {
        path: 'guesthouses/:slug/booking',
        element: <BookingPage />,
      },
      {
        path: 'guesthouses/:slug/booking/review',
        element: <BookingPage />,
      },
      {
        path: 'booking-request-success',
        element: <BookingRequestSuccessPage />,
      },
      {
        path: 'booking-management/:token',
        element: <BookingManagementPage />,
      },
      {
        path: 'star-tours',
        element: <TourismMapPage />,
      },
    ],
  },
  {
    path: '*',
    element: <NotFoundPage />,
  },
]
