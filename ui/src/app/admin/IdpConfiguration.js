import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { ConfigurationsProvider } from './hoc/ConfigurationsProvider';
import { NewConfiguration } from './container/NewConfiguration';
import { EditConfiguration } from './container/EditConfiguration';
import { ConfigurationList } from './container/ConfigurationList';

export function IdpConfiguration() {

    return (
        <>
            <Routes>
                <Route path={`list`} element={
                    <ConfigurationsProvider>
                        {(configurations, onDelete) =>
                            <ConfigurationList configurations={configurations} onDelete={onDelete} />
                        }
                    </ConfigurationsProvider>
                } />
                <Route path={`new`} element={
                    <ConfigurationsProvider>
                        {(configurations) =>
                            <NewConfiguration configurations={configurations} />
                        }
                    </ConfigurationsProvider>
                    
                } />
                <Route path={`:id/edit`} element={
                    <ConfigurationsProvider>
                        {(configurations) =>
                            <EditConfiguration configurations={configurations} />
                        }
                    </ConfigurationsProvider>
                } />
                <Route path={``} exact element={ 
                    <Navigate to={`list`} />
                } />
            </Routes>
        </>
    );
}