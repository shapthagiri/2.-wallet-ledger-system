
import axiosInstance from '../api/axiosInstance'

export type AuthRequest = {
    email: string
    password: string
}

export type LoginResponse = {
    accessToken: string
    tokenType: string
    expiresIn: number
}

// Sign In
export const login = async (
    credentials: AuthRequest
): Promise<LoginResponse> => {

    const response = await axiosInstance.post<LoginResponse>(
        '/api/v1/auth/login',
        credentials
    )

    const data = response.data

    localStorage.setItem('accessToken', data.accessToken)

    return data
}

// Sign Up
export const register = async (
    credentials: AuthRequest
): Promise<void> => {

    await axiosInstance.post(
        '/api/v1/auth/register',
        credentials
    )
}
