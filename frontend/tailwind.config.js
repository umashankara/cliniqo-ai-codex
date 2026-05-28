/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        primary: { 50: '#EFF6FF', 500: '#2563EB', 600: '#1D4ED8', 700: '#1E40AF' },
        secondary: { 50: '#EEF2FF', 500: '#6366F1', 700: '#4338CA' },
        success: { 50: '#F0FDF4', 500: '#22C55E', 700: '#15803D' },
        warning: { 50: '#FFFBEB', 500: '#F59E0B', 700: '#B45309' },
        error: { 50: '#FEF2F2', 500: '#EF4444', 700: '#B91C1C' },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
