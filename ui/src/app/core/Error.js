import React, { Fragment } from 'react';

import { Alert } from 'react-bootstrap';
import { Link } from 'react-router-dom';

import Footer from './components/Footer';
import Header from './components/Header';

export function Error () {
    return (
        <Fragment>
            <Header />
                <main className="container my-5">
                    <Alert variant='danger'>
                        <h4 className="alert-heading">Oops!</h4>
                        <p>There was a problem processing this request.</p>
                        <hr />
                        <Link to="/dashboard" className="btn btn-dark">Go to dashboard</Link>
                    </Alert>
                </main>
            <Footer />
        </Fragment>
    );
}