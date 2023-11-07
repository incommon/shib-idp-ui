import React from 'react';

import { QueryParamProvider } from 'use-query-params';
import { ReactRouter6Adapter } from 'use-query-params/adapters/react-router-6';
import Header from './core/components/Header';
import Footer from './core/components/Footer';
import { Outlet } from 'react-router';
import { NotificationList } from './notifications/component/NotificationList';

export function Root () {
    return (
        <QueryParamProvider adapter={ReactRouter6Adapter}>
            <Header />
                <main className="pad-content">
                    <Outlet />
                    <NotificationList />
                </main>
            <Footer />
        </QueryParamProvider>
    );
}