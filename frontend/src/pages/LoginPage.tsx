import { useState, FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { authApi } from '../api/auth'
import { useAuthStore } from '../store/authStore'
import toast from 'react-hot-toast'
import { Eye, EyeOff } from "lucide-react";

export default function LoginPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false);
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
  await authApi.register({ username, email, password })

  toast.success("Account created! Please sign in.")

  setIsRegister(false)
  setPassword("")
  return
}else {
        const { data } = await authApi.login(email, password)
        login(data.data.user, data.data.accessToken, data.data.refreshToken)
        toast.success(`Welcome back, ${data.data.user.username}!`)
      }
      navigate('/dashboard')
    } catch (err: any) {
  console.log(err.response?.data);

  const data = err.response?.data;

  const message =
    data?.errors?.password ||
    data?.errors?.email ||
    data?.errors?.username ||
    data?.message ||
    "Authentication failed";

  toast.error(message);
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
  <label className="block text-sm text-gray-400 mb-1">Password</label>

  <div className="relative">

    <input
      className="input w-full pr-10"
      type={showPassword ? "text" : "password"}
      value={password}
      onChange={(e) => setPassword(e.target.value)}
      placeholder={
        isRegister
          ? "Min 8 chars, upper+lower+digit+symbol"
          : "••••••••"
      }
      required
    />

    <button
      type="button"
      className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-white"
      onClick={() => setShowPassword(!showPassword)}
    >
      {showPassword ? <EyeOff size={20}/> : <Eye size={20}/>}
    </button>

  </div>

  {/* 👇 ADD THE PASSWORD REQUIREMENTS HERE */}

  {isRegister && (
    <div className="text-xs text-gray-400 mt-2 space-y-1">

      <p className={password.length >= 8 ? "text-green-500" : ""}>
        ✓ Minimum 8 characters
      </p>

      <p className={/[A-Z]/.test(password) ? "text-green-500" : ""}>
        ✓ One uppercase letter
      </p>

      <p className={/[a-z]/.test(password) ? "text-green-500" : ""}>
        ✓ One lowercase letter
      </p>

      <p className={/\d/.test(password) ? "text-green-500" : ""}>
        ✓ One number
      </p>

      <p className={/[@$!%*?&]/.test(password) ? "text-green-500" : ""}>
        ✓ One special character
      </p>

    </div>
  )}

</div>
            )}
            <div>
              <label className="block text-sm text-gray-400 mb-1">Email</label>
              <input className="input w-full" type="email" value={email}
                onChange={e => setEmail(e.target.value)} placeholder="you@example.com" required />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Password</label>
              <div className="relative">

<input
className="input w-full pr-10"
type={showPassword ? "text" : "password"}
value={password}
onChange={(e) => setPassword(e.target.value)}
placeholder={
isRegister
? "Min 8 chars, upper+lower+digit+symbol"
: "••••••••"
}
required
/>

<button
type="button"
className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-white"
onClick={() => setShowPassword(!showPassword)}
>

{showPassword ? <EyeOff size={20}/> : <Eye size={20}/>}

</button>

</div>
            </div>
            <button
className="btn-primary w-full py-2.5"
disabled={
loading ||

(isRegister && (

username.length < 3 ||

password.length < 8 ||

!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).+$/.test(password)

))
}
>
              {
loading
? (isRegister ? "Creating Account..." : "Signing In...")
: (isRegister ? "Create Account" : "Sign In")
}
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
