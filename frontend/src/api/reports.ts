import { client } from './client'

export const reportsApi = {

  exportPdf: () =>
    client.get('/reports/apis/pdf', {
      responseType: 'blob'
    }),

    exportCsv: () =>
    client.get('/reports/apis/csv', {
        responseType: 'blob'
    }),

}