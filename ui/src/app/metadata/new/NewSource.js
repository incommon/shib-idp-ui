import React, { createContext } from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import Translate from '../../i18n/components/translate';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faCopy, faLink, faPlusSquare } from '@fortawesome/free-solid-svg-icons';

export const ShowNavContext = createContext(true);

export function NewSource() {

    const [showNav, setShowNav] = React.useState(true);

    const btnClasses = 'btn btn-lg btn-block d-flex flex-column justify-content-center align-items-center';

    return (
        <div className="container-fluid p-3">
            <section className="section" aria-label="Add a new metadata source - how are you adding the metadata information?" tabIndex="0">
                <div className="section-header bg-info p-2 text-white">
                    <div className="row justify-content-between">
                        <div className="col-md-12">
                            <span className="lead"><Translate value="label.add-a-new-metadata-resolver">Add a new metadata source</Translate></span>
                        </div>
                    </div>
                </div>
                <div className="section-body p-4 border border-top-0 border-info">
                    {showNav && <>
                        <h3><Translate value="label.how-are-you-adding-the-metadata-information">How are you adding the metadata information?</Translate></h3>
                        <br />
                        <div className="row">
                            <div className="col col-xl-6 col-lg-9 col-xs-12">
                                <div className="d-flex justify-content-between">
                                    <div className="resolver-nav-option">
                                        <NavLink type="button"
                                            to="upload"
                                            aria-label="Upload local metadata file or use a metadata URL"
                                            role="button"
                                            className={({ isActive }) =>
                                                isActive ? `${btnClasses} btn-primary` : `${btnClasses} btn-secondary`
                                            }>
                                            <Translate value="label.upload-url">Upload/URL</Translate>
                                            <FontAwesomeIcon icon={faLink} size="2x" />
                                        </NavLink>
                                    </div>
                                    <div className="">
                                        <span className="subheading-1">&nbsp;<Translate value="label.or">or</Translate>&nbsp;</span>
                                    </div>
                                    <div className="resolver-nav-option">
                                        <NavLink type="button"
                                            aria-label="Create metadata source using the wizard"
                                            role="button"
                                            to="blank"
                                            className={({ isActive }) =>
                                                isActive ? `${btnClasses} btn-info` : `${btnClasses} btn-secondary`
                                            }>
                                            <Translate value="action.create">Create</Translate>
                                            <FontAwesomeIcon icon={faPlusSquare} size="2x" />
                                        </NavLink>
                                    </div>
                                    <div className="">
                                        <span className="subheading-1">&nbsp;<Translate value="label.or">or</Translate>&nbsp;</span>
                                    </div>
                                    <div className="resolver-nav-option">
                                        <NavLink type="button"
                                            aria-label="Copy a metadata source"
                                            role="button"
                                            to="copy"
                                            className={({ isActive }) =>
                                                isActive ? `${btnClasses} btn-warning` : `${btnClasses} btn-secondary`
                                            }>
                                            <Translate value="action.copy">Copy</Translate>
                                            <FontAwesomeIcon icon={faCopy} size="2x"/>
                                        </NavLink>
                                    </div>
                                </div>
                                <hr />
                            </div>
                        </div>
                    </>}
                    <ShowNavContext.Provider value={ { showNav, setShowNav } }>
                    <Outlet />
                    </ShowNavContext.Provider>
                </div>
            </section>
        </div>
    );
}