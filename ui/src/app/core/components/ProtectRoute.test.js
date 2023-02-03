import React from 'react';
import { render, screen } from '@testing-library/react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { ProtectRoute } from './ProtectRoute';

const mockIsAdmin = jest.fn();

jest.mock('../user/UserContext', () => ({
    useIsAdmin: () => mockIsAdmin(),
    useCurrentUser: () => ({role: 'ROLE_ADMIN'}),
}));

describe('AdminRoute user is admin', () => {
    beforeEach(() => {
        mockIsAdmin.mockReturnValue(true);
    });

    it('should render the component if user is an admin', () => {
        render(<ProtectRoute redirectTo={"/dashboard"}><React.Fragment>hi there</React.Fragment></ProtectRoute>, { wrapper: BrowserRouter });
        expect(screen.getByText('hi there')).toBeInTheDocument();
    });
});

describe('AdminRoute user is NOT admin', () => {
    beforeEach(() => {
        mockIsAdmin.mockReturnValue(false);
    });

    it('should redirect the user to the dashboard if not admin', () => {
        render(<Routes>
            <Route path="/" element={<Navigate to="/dashboard"/> } />
            <Route path="/dashboard" element={ <React.Fragment>dashboard</React.Fragment> } />
            <Route path="/admin" element={ <ProtectRoute redirectTo={'/dashboard'}><React.Fragment>hi there</React.Fragment></ProtectRoute> } />
        </Routes>, { wrapper: BrowserRouter });
        expect(screen.getByText('dashboard')).toBeInTheDocument();
    });
});