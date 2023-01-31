import React from 'react';
import {
    BrowserRouter,
    Navigate,
    Routes,
    Route,
} from "react-router-dom";
import { QueryParamProvider } from 'use-query-params';
import { Provider as HttpProvider } from 'use-http';
import { ReactRouter6Adapter } from 'use-query-params/adapters/react-router-6';
import Button from 'react-bootstrap/Button';

import './App.scss';
import { I18nProvider } from './i18n/context/I18n.provider';
import Footer from './core/components/Footer';
import { get_cookie } from './core/utility/get_cookie';

import Dashboard from './dashboard/view/Dashboard';
import Header from './core/components/Header';
import { UserProvider } from './core/user/UserContext';
import { Metadata } from './metadata/Metadata';
import { Attribute } from './metadata/Attribute';
import { NotificationList } from './notifications/component/NotificationList';
import { NewSource } from './metadata/new/NewSource';
import { NewProvider } from './metadata/new/NewProvider';
import { Filter } from './metadata/Filter';
import { Contention } from './metadata/contention/ContentionContext';
import { SessionModal } from './core/user/SessionModal';
import { Roles } from './admin/Roles';
import { Groups } from './admin/Groups';
import { BASE_PATH } from './App.constant';
import { ProtectRoute } from './core/components/ProtectRoute';
import { IdpConfiguration } from './admin/IdpConfiguration';
import { DynamicRegistration } from './dynamic-registration/DynamicRegistration';

// import { useBlocker } from './core/hooks/useBlocker';

function App() {

    const [showTimeout] = React.useState();

    const httpOptions = {
        cachePolicy: 'no-cache',
        redirect: 'manual',
        interceptors: {
            request: async ({options, url, path, route}) => {
                options.headers['X-XSRF-TOKEN'] = get_cookie('XSRF-TOKEN');

                return options;
            },
            response: async ({response}) => {
                if (response.type === "opaqueredirect") {
                    //setShowTimeout(true);
                }

                return response;
            }
        }
    };

    return (
        <div className="app-root d-flex flex-column justify-content-between">
            <HttpProvider options={httpOptions}>
                <UserProvider>
                    <I18nProvider>
                        <SessionModal show={showTimeout}>
                            <Button variant="primary" onClick={() => window.location.reload()}>Log in</Button>
                        </SessionModal>
                        <Contention>
                            <BrowserRouter basename={BASE_PATH}>
                                <QueryParamProvider adapter={ReactRouter6Adapter}>
                                <Header />
                                <main className="pad-content">
                                    <Routes>
                                        <Route exact path="/" element={<Navigate to="/dashboard" />} />
                                        <Route path="dashboard/*" element={<Dashboard />} />
                                        <Route path="metadata/source/new/*" element={<NewSource />} />
                                        <Route path="dynamic-registration/*" element={
                                            <DynamicRegistration />
                                        } />
                                        <Route path="metadata/provider/new/*" element={
                                            <ProtectRoute redirectTo="/dashboard">
                                                <NewProvider />
                                            </ProtectRoute>
                                        } />
                                        <Route path="metadata/attributes/*"  element={
                                            <ProtectRoute redirectTo="/dashboard">
                                                <Attribute />
                                            </ProtectRoute>
                                        } />
                                        <Route path="metadata/provider/:id/filter/*"  element={
                                            <ProtectRoute redirectTo="/dashboard">
                                                <Filter />
                                            </ProtectRoute>
                                        } />
                                        <Route path="metadata/:type/:id/*" element={<Metadata />} />
                                        <Route path="roles/*" element={
                                            <ProtectRoute redirectTo="/dashboard">
                                                <Roles />
                                            </ProtectRoute>
                                        } />
                                        <Route path="groups/*" element={
                                            <ProtectRoute redirectTo="/dashboard">
                                                <Groups />
                                            </ProtectRoute>
                                        } />
                                        <Route path="configurations/*" element={
                                            <ProtectRoute redirectTo="/dashboard">
                                                <IdpConfiguration />
                                            </ProtectRoute>
                                        } />
                                        <Route path="*" element={ <Navigate to="/dashboard" />} />
                                    </Routes>
                                    <NotificationList />
                                </main>
                                <Footer />
                                </QueryParamProvider>
                            </BrowserRouter>
                        </Contention>
                    </I18nProvider>
                </UserProvider>
            </HttpProvider>
        </div>
    );
}
export default App;
