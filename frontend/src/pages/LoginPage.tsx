import { useState, FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { authApi } from '../api/auth'
import { useAuthStore } from '../store/authStore'
import toast from 'react-hot-toast'

export default function LoginPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [isRegister, setIsRegister] = useState(false)
  const [username, setUsername] = useState('')
  const { login } = useAuthStore()
  const navigate = useNavigate()

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setLoading(true)
    try {
      if (isRegister) {
        const { data } = await authApi.register({ username, email, password })
        login(data.data.user, data.data.accessToken, data.data.refreshToken)
        toast.success('Account created!')
      } else {
        const { data } = await authApi.login(email, password)
        login(data.data.user, data.data.accessToken, data.data.refreshToken)
        toast.success(`Welcome back, ${data.data.user.username}!`)
      }
      navigate('/dashboard')
    } catch (err: any) {
      toast.error(err?.response?.data?.message || 'Authentication failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-gray-950 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <span className="text-6xl">🛡️</span>
          <h1 className="text-3xl font-bold text-white mt-3">API Sentinel</h1>
          <p className="text-gray-400 mt-1">Production API Monitoring Platform</p>
        </div>
        <div className="card">
          <h2 className="text-xl font-semibold text-white mb-6">{isRegister ? 'Create Account' : 'Sign In'}</h2>
          <form onSubmit={handleSubmit} className="space-y-4">
            {isRegister && (
              <div>
                <label className="block text-sm text-gray-400 mb-1">Username</label>
                <input className="input w-full" value={username} onChange={e => setUsername(e.target.value)}
                  placeholder="johndoe" required minLength={3} />
              </div>
            )}
            <div>
              <label className="block text-sm text-gray-400 mb-1">Email</label>
              <input className="input w-full" type="email" value={email}
                onChange={e => setEmail(e.target.value)} placeholder="you@example.com" required />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Password</label>
              <input className="input w-full" type="password" value={password}
                onChange={e => setPassword(e.target.value)}
                placeholder={isRegister ? 'Min 8 chars, upper+lower+digit+symbol' : '••••••••'} required />
            </div>
            <button className="btn-primary w-full py-2.5" disabled={loading}>
              {loading ? 'Please wait...' : isRegister ? 'Create Account' : 'Sign In'}
            </button>
          </form>
          {!isRegister && (
            <p className="text-xs text-gray-500 mt-4 text-center">
              Default admin: admin@apisentinel.com / Admin@123
            </p>
          )}
          <button onClick={() => setIsRegister(!isRegister)}
            className="mt-4 w-full text-sm text-primary-400 hover:text-primary-300 transition-colors">
            {isRegister ? 'Already have an account? Sign in' : "Don't have an account? Register"}
          </button>
        </div>
      </div>
    </div>
  )
}
