/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        canvas: '#F7F7F5',
        surface: '#FFFFFF',
        borderline: '#E5E5E0',
        ink: '#141413',
        muted: '#5F5F5A',
        brand: '#E14D2A',
        success: '#15803D',
      },
      borderRadius: {
        card: '12px',
        btn: '10px',
      },
      fontFamily: {
        sans: [
          'Inter',
          'Noto Sans Devanagari',
          'Noto Sans Bengali',
          'Noto Sans Telugu',
          'system-ui',
          'sans-serif',
        ],
        urdu: ['Noto Nastaliq Urdu', 'Noto Sans Arabic', 'serif'],
      },
    },
  },
  plugins: [],
};
