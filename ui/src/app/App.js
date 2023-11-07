import React from 'react';
import {
    RouterProvider,
} from "react-router-dom";
import { Provider as HttpProvider } from 'use-http';
import Button from 'react-bootstrap/Button';

import './App.scss';
import { I18nProvider } from './i18n/context/I18n.provider';
import { UserProvider } from './core/user/UserContext';

import { get_cookie } from './core/utility/get_cookie';

import { Contention } from './metadata/contention/ContentionContext';
import { SessionModal } from './core/user/SessionModal';


import { router } from './App.router';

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
                            <RouterProvider router={router} />
                        </Contention>
                    </I18nProvider>
                </UserProvider>
            </HttpProvider>
        </div>
    );
}
export default App;
