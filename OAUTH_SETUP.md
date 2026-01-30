# Google OAuth Setup Guide

## Prerequisites
- Google Cloud Console account
- Project with OAuth 2.0 credentials

## Step 1: Create Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Click "Select a project" → "New Project"
3. Enter project name: "BrightBud"
4. Click "Create"

## Step 2: Enable Google+ API

1. In the Google Cloud Console, go to "APIs & Services" → "Library"
2. Search for "Google+ API"
3. Click "Enable"

## Step 3: Create OAuth 2.0 Credentials

1. Go to "APIs & Services" → "Credentials"
2. Click "Create Credentials" → "OAuth client ID"
3. Select "Web application"
4. Configure:
   - **Name**: BrightBud Web Client
   - **Authorized JavaScript origins**:
     - `http://localhost:3000`
     - `http://127.0.0.1:3000`
   - **Authorized redirect URIs**:
     - `http://localhost:3000/api/auth/google/callback`
     - `http://127.0.0.1:3000/api/auth/google/callback`
5. Click "Create"
6. **Save your Client ID and Client Secret**

## Step 4: Update Environment Variables

Edit your `.env` file:

```bash
# Google OAuth Configuration
GOOGLE_CLIENT_ID=your_client_id_here.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=your_client_secret_here
GOOGLE_CALLBACK_URL=http://localhost:3000/api/auth/google/callback

# Session Secret
SESSION_SECRET=your_random_secret_key_here
```

## Step 5: Test OAuth Flow

1. Start the server:
   ```bash
   npm start
   ```

2. Navigate to:
   ```
   http://localhost:3000/google-signin.html
   ```

3. Click "Sign in with Google"

4. Select your Google account

5. Grant permissions

6. You should be redirected back with a token

## Troubleshooting

### Error: "redirect_uri_mismatch"
- Verify redirect URI in Google Console matches exactly
- Check for http vs https
- Ensure no trailing slashes

### Error: "invalid_client"
- Check Client ID and Secret in `.env`
- Restart server after changing `.env`

### Error: "access_denied"
- User denied permission
- Check OAuth consent screen configuration

## Production Deployment

For production, update:

1. **Authorized origins**:
   - `https://yourdomain.com`

2. **Redirect URIs**:
   - `https://yourdomain.com/api/auth/google/callback`

3. **Environment variables**:
   ```bash
   NODE_ENV=production
   GOOGLE_CALLBACK_URL=https://yourdomain.com/api/auth/google/callback
   ```

## Security Best Practices

- ✅ Never commit `.env` to git
- ✅ Use HTTPS in production
- ✅ Rotate secrets regularly
- ✅ Implement CSRF protection
- ✅ Validate all OAuth responses
- ✅ Use secure session cookies

## Testing

Test the OAuth flow:

```bash
# 1. Start server
npm start

# 2. Open browser
http://localhost:3000/google-signin.html

# 3. Check console for any errors
# 4. Verify token is generated
# 5. Check database for new user entry
```

---

**Status**: OAuth integration complete! ✅

