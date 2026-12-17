
import { useState, type FormEvent } from 'react'
import { login, register } from '../services/authService'

type LoginProps = {
    onLoginSuccess: () => void
}

function Login({ onLoginSuccess }: LoginProps) {

    const [isSignUp, setIsSignUp] = useState(false)

    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')

    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault()

        setLoading(true)
        setError('')
        setSuccess('')

        try {
            if (isSignUp) {
                await register({ email, password })

                setSuccess('Account created successfully! Please sign in.')
                setPassword('')
                setIsSignUp(false)

            } else {
                await login({ email, password })
                onLoginSuccess()
            }

        } catch (error: any) {
            const message = error.response?.data?.message

            setError(
                message ||
                (isSignUp
                    ? 'Registration failed. Please try again.'
                    : 'Login failed. Please check your email and password.')
            )

        } finally {
            setLoading(false)
        }
    }

    const switchMode = (signUp: boolean) => {
        setIsSignUp(signUp)
        setError('')
        setSuccess('')
        setPassword('')
    }

    return (
        <div className="min-h-screen flex items-center justify-center bg-[#0b1020] px-4">

            <form
                onSubmit={handleSubmit}
                className="w-full max-w-md rounded-2xl bg-[#151c32] p-8 shadow-xl"
            >

                <h1 className="mb-2 text-3xl font-bold text-white">
                    Wallet Ledger
                </h1>

                <p className="mb-6 text-gray-400">
                    {isSignUp
                        ? 'Create your wallet account.'
                        : 'Sign in to access your wallet.'}
                </p>

                {/* Sign In / Sign Up toggle */}
                <div className="mb-6 grid grid-cols-2 rounded-lg bg-[#0b1020] p-1">

                    <button
                        type="button"
                        onClick={() => switchMode(false)}
                        className={`rounded-md p-2 font-medium transition ${
                            !isSignUp
                                ? 'bg-violet-600 text-white'
                                : 'text-gray-400 hover:text-white'
                        }`}
                    >
                        Sign In
                    </button>

                    <button
                        type="button"
                        onClick={() => switchMode(true)}
                        className={`rounded-md p-2 font-medium transition ${
                            isSignUp
                                ? 'bg-violet-600 text-white'
                                : 'text-gray-400 hover:text-white'
                        }`}
                    >
                        Sign Up
                    </button>

                </div>

                {/* Email */}
                <label className="mb-2 block text-sm text-gray-300">
                    Email
                </label>

                <input
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="Enter your email"
                    required
                    autoComplete="email"
                    className="mb-5 w-full rounded-lg border border-gray-700 bg-[#0b1020] p-3 text-white outline-none focus:border-violet-500"
                />

                {/* Password */}
                <label className="mb-2 block text-sm text-gray-300">
                    Password
                </label>

                <input
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter your password"
                    required
                    minLength={8}
                    autoComplete={isSignUp ? 'new-password' : 'current-password'}
                    className="mb-5 w-full rounded-lg border border-gray-700 bg-[#0b1020] p-3 text-white outline-none focus:border-violet-500"
                />

                {/* Error message */}
                {error && (
                    <p className="mb-4 text-sm text-red-400">
                        {error}
                    </p>
                )}

                {/* Success message */}
                {success && (
                    <p className="mb-4 text-sm text-emerald-400">
                        {success}
                    </p>
                )}

                {/* Submit */}
                <button
                    type="submit"
                    disabled={loading}
                    className="w-full rounded-lg bg-violet-600 p-3 font-semibold text-white transition hover:bg-violet-700 disabled:opacity-50"
                >
                    {loading
                        ? (isSignUp ? 'Creating account...' : 'Signing in...')
                        : (isSignUp ? 'Create Account' : 'Sign In')}
                </button>

            </form>
        </div>
    )
}

export default Login
