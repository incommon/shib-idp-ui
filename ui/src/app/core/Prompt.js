import React from 'react';

import Modal from 'react-bootstrap/Modal';
import Button from 'react-bootstrap/Button';
import Translate from '../i18n/components/translate';

export function Prompt({
    show,
    message,
    title,
    onConfirm,
    onCancel,
    confirmButtonText,
    cancelButtonText,
}) {

    return (
        <Modal show={show} onHide={onCancel}>
            <Modal.Header closeButton>
                <Modal.Title>{title}</Modal.Title>
            </Modal.Header>

            <Modal.Body>
                <p><Translate value={message}>{message}</Translate></p>
            </Modal.Body>

            <Modal.Footer className="justify-content-start">
                <Button variant="primary" onClick={onConfirm}><Translate value={confirmButtonText} /></Button>
                <Button onClick={onCancel} variant="outline-secondary"><Translate value={cancelButtonText} /></Button>
            </Modal.Footer>
        </Modal>
    );
}
