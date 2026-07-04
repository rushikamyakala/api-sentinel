import { useState, useEffect, FormEvent } from 'react'
import { apisApi, CreateApiPayload } from '../../api/apis'
import type { Api } from '../../types'
import toast from 'react-hot-toast'

const HTTP_METHODS = ['GET','POST','PUT','DELETE','HEAD','OPTIONS','PATCH']
const AUTH_TYPES = ['NONE','BEARER','BASIC','API_KEY']

interface Props { api: Api | null; onClose: () => void; onSaved: () => void }

export default function ApiFormModal({ api, onClose, onSaved }: Props) {
  const [form, setForm] = useState<CreateApiPayload>({
    name: '', url: 'https://', method: 'GET', timeoutMs: 10000,
    checkIntervalMs: 60000, expectedStatusCode: 200, authType: 'NONE',
  })
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (api) {
      setForm({
        name: api.name, url: api.url, method: api.method,
        timeoutMs: api.timeoutMs, checkIntervalMs: api.checkIntervalMs,
        expectedStatusCode: api.expectedStatusCode, description: api.description,
        authType: 'NONE',
      })
    }
  }, [api])

  const set = (key: keyof CreateApiPayload, val: any) => setForm(f => ({ ...f, [key]: val }))

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setLoading(true)
    try {
      if (api) { await apisApi.update(api.id, form); toast.success('API updated') }
      else { await apisApi.create(form); toast.success('API created') }
      onSaved()
    } catch (err: any) {
      toast.error(err?.response?.data?.message || 'Save failed')
    } finally { setLoading(false) }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm">
      <div className="bg-gray-900 border border-gray-800 rounded-xl w-full max-w-2xl max-h-[90vh] overflow-y-auto">
        <div className="flex items-center justify-between p-6 border-b border-gray-800">
          <h2 className="text-lg font-semibold text-white">{api ? 'Edit API' : 'Add New API'}</h2>
          <button onClick={onClose} className="text-gray-400 hover:text-white text-xl">✕</button>
        </div>
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="md:col-span-2">
              <label className="block text-sm text-gray-400 mb-1">API Name *</label>
              <input className="input w-full" value={form.name} onChange={e => set('name', e.target.value)}
                placeholder="My Production API" required />
            </div>
            <div className="md:col-span-2">
              <label className="block text-sm text-gray-400 mb-1">URL *</label>
              <input className="input w-full" value={form.url} onChange={e => set('url', e.target.value)}
                placeholder="https://api.example.com/health" required />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">HTTP Method</label>
              <select className="input w-full" value={form.method} onChange={e => set('method', e.target.value)}>
                {HTTP_METHODS.map(m => <option key={m}>{m}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Expected Status Code</label>
              <input className="input w-full" type="number" value={form.expectedStatusCode}
                onChange={e => set('expectedStatusCode', parseInt(e.target.value))} min={100} max={599} />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Timeout (ms)</label>
              <input className="input w-full" type="number" value={form.timeoutMs}
                onChange={e => set('timeoutMs', parseInt(e.target.value))} min={1000} max={60000} />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Check Interval (ms)</label>
              <input className="input w-full" type="number" value={form.checkIntervalMs}
                onChange={e => set('checkIntervalMs', parseInt(e.target.value))} min={10000} />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Auth Type</label>
              <select className="input w-full" value={form.authType} onChange={e => set('authType', e.target.value)}>
                {AUTH_TYPES.map(t => <option key={t}>{t}</option>)}
              </select>
            </div>
            {form.authType !== 'NONE' && (
              <div>
                <label className="block text-sm text-gray-400 mb-1">Auth Value</label>
                <input className="input w-full" value={form.authValue || ''}
                  onChange={e => set('authValue', e.target.value)}
                  placeholder={form.authType === 'BEARER' ? 'your-token' : 'user:pass'} />
              </div>
            )}
            <div className="md:col-span-2">
              <label className="block text-sm text-gray-400 mb-1">Description</label>
              <textarea className="input w-full h-20 resize-none" value={form.description || ''}
                onChange={e => set('description', e.target.value)} placeholder="Optional description..." />
            </div>
          </div>
          <div className="flex gap-3 pt-2">
            <button type="submit" className="btn-primary flex-1 py-2.5" disabled={loading}>
              {loading ? 'Saving...' : (api ? 'Update API' : 'Create API')}
            </button>
            <button type="button" onClick={onClose} className="btn-secondary px-6">Cancel</button>
          </div>
        </form>
      </div>
    </div>
  )
}
