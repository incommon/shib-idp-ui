import React from 'react';
import { Outlet } from 'react-router-dom';

export function DynamicRegistration () {

    return (
        <div className='container-fluid p-3'>
            <Outlet />
        </div>
    )
}