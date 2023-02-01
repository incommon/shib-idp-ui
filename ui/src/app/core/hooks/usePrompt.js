import React, { createElement } from 'react';

import { unstable_useBlocker as useBlocker } from 'react-router';
import { Prompt } from '../Prompt';

export function usePrompt(when, message, {
    title = 'Are you sure?',
    confirmButtonText = `action.discard-changes`,
    cancelButtonText = `action.cancel`
} = {
    title: 'Are you sure?',
    confirmButtonText: `action.discard-changes`,
    cancelButtonText: `action.cancel`
}) {
    let blocker = useBlocker(when);
    const [show, setShow] = React.useState(false);

    console.log(blocker);

    React.useEffect(() => {
        if (blocker.state === "blocked" && !when) {
            blocker.reset();
        }
    }, [blocker, when]);

    React.useEffect(() => {
        if (blocker.state === "blocked") {
            setShow(true);
        }
    }, [blocker]);

    return createElement(
                Prompt,
                {
                    show,
                    message,
                    title,
                    confirmButtonText,
                    cancelButtonText,
                    onConfirm: () => {
                        setShow(false);
                        blocker.proceed();
                    },
                    onCancel: () => {
                        setShow(false);
                        blocker.reset();
                    }
                });

}
