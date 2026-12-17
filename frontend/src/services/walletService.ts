
import axiosInstance from '../api/axiosInstance'
import type { WalletResponse } from '../types/wallet'

export const getMyWallet = async (): Promise<WalletResponse> => {
    const response = await axiosInstance.get<WalletResponse>(
        '/api/v1/accounts/me'
    )

    return response.data
}
