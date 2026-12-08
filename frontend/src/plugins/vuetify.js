import 'vuetify/styles'
import '@mdi/font/css/materialdesignicons.css'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'

export default createVuetify({
  components,
  directives,
  theme: {
    defaultTheme: 'telco',
    themes: {
      telco: {
        dark: false,
        colors: {
          primary: '#019DF4',
          secondary: '#0B1C2C',
          background: '#EEF3F8',
          surface: '#FFFFFF',
          error: '#C62828',
          success: '#2E7D32',
        },
      },
    },
  },
})
