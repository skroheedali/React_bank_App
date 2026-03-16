export default {
    content: ['./index.html', './src/**/*.{ts,tsx}'],
    theme: {
        extend: {
            colors: {
                bank: {
                    50: '#eff6ff',
                    100: '#dbeafe',
                    500: '#2563eb',
                    600: '#1d4ed8',
                    700: '#1e40af',
                    900: '#0f172a'
                }
            },
            boxShadow: {
                card: '0 8px 30px rgba(15, 23, 42, 0.08)'
            }
        }
    },
    plugins: []
};
