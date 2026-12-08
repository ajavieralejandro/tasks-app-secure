var OAuthLogin = (props) => {

    if(location.search) {

        const urlParams = new URLSearchParams(location.search.substring(1));
        const code = urlParams.get("code");
        const codeVerifier = sessionStorage.getItem("codeVerifier");
        sessionStorage.removeItem("codeVerifier");

        if (code && codeVerifier) {

            const tokenParams = new Map();

            tokenParams.set('grant_type', 'authorization_code');
            tokenParams.set('client_id', 'tasks_app');
            tokenParams.set('code', code);
            tokenParams.set('redirect_uri', 'http://127.0.0.1:8888/tasks-service/dashboard/loginOAuth');
            tokenParams.set('code_verifier', codeVerifier);

            console.group('[OAUTH AUDIT - STEP 2: TOKEN EXCHANGE]');
            console.log('1. URL actual de retorno:', window.location.href);
            console.log('2. Authorization code recibido:', code);
            console.log('3. codeVerifier leído de sessionStorage:', codeVerifier);
            console.log('4. redirect_uri:', tokenParams.get('redirect_uri'));
            console.log('5. Payload enviado:', Object.fromEntries(tokenParams));
            console.groupEnd();

            oauthService.getToken(tokenParams,
                response => {
                    console.log('[OAUTH AUDIT - STEP 3: TOKEN RESPONSE]', response);
                    const accessToken = response.access_token;
                    
                    const jwtToken = jwt.parseJwtToken(accessToken);
                    jwt.storeJwtToken(accessToken);
                    // id_token will be required later to logout the user from
                    // the OpenID Provider (see Navbar.js).
                    sessionStorage.setItem("idToken", response.id_token);
                    props.dispatch({
                        type: 'login',
                        user: jwtToken.sub,
                        roles: jwtToken.roles,
                        token: accessToken
                    });
                },
                (err) => {
                    console.error('[OAUTH AUDIT - ERROR]', err);
                    alerts.error('Access denied!');
                });

        }

        return (<ReactRouterDOM.Redirect to="/"/>);

    }

    alerts.error('Access denied!');
    return (<ReactRouterDOM.Redirect to="/"/>);

};

OAuthLogin = ReactRedux.connect()(OAuthLogin);