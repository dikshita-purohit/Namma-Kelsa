# Cloudinary Setup Guide

This project now uses Cloudinary for image storage instead of Firebase Storage.

## Setup Instructions

### 1. Create a Cloudinary Account
- Sign up at [cloudinary.com](https://cloudinary.com)
- Navigate to your dashboard

### 2. Get Your Credentials
- **Cloud Name**: Found in your Cloudinary dashboard (top of the page)
- **Upload Preset**: You need to create an unsigned upload preset

### 3. Create an Unsigned Upload Preset (CRITICAL)
1. Go to Settings > Upload in Cloudinary dashboard
2. Click "Add upload preset" or "Create upload preset"
3. Name it something like `namma_kelsa_uploads` (remember this exact name)
4. **IMPORTANT**: Set "Signing Mode" to "Unsigned"
5. Under "Allowed formats", select "Images"
6. Under "Upload options", you can configure:
   - Folder: `namma_kelsa` (optional but recommended)
   - Transformation: Auto format and quality (recommended)
7. Click "Save"

**Note**: The upload preset MUST be set to "Unsigned" mode, otherwise the API will require an API key which we don't expose in client apps.

### 4. Set Environment Variables

#### Using local.properties (Recommended for development)
Add these lines to your `local.properties` file in the project root:
```
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_UPLOAD_PRESET=your_upload_preset
```

**Important**: After adding these lines, you must:
1. Sync Gradle (File > Sync Project with Gradle Files)
2. Rebuild the project (Build > Rebuild Project)
3. Run the app again

This will generate BuildConfig fields that the app can read.

#### Option B: Using System Environment Variables
Set these in your system environment:
```
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_UPLOAD_PRESET=your_upload_preset
```

#### Option C: For Production
In your production environment (CI/CD, server, etc.), set these as environment variables.

## Migration Notes

- All image uploads now go to Cloudinary instead of Firebase Storage
- Image URLs stored in Firestore will be Cloudinary URLs
- Old Firebase Storage URLs will need to be migrated manually if needed
- The app uses Coil to load images, which works seamlessly with Cloudinary URLs

## Features

- **Profile Photos**: Uploaded to `namma_kelsa/profiles/` folder
- **Gallery Images**: Uploaded to `namma_kelsa/gallery/{uid}/` folder
- **Automatic Transformations**: Images are automatically optimized and resized
- **Secure URLs**: All URLs use HTTPS

## Troubleshooting

If uploads fail:
1. Check that your Cloudinary credentials are correct
2. Verify your upload preset is set to "Unsigned"
3. Check your Cloudinary account has sufficient bandwidth/storage
4. Review the app logs for specific error messages
