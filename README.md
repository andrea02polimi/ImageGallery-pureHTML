# Image Gallery (Pure HTML Version) 

This project implements a multi-page web application for managing an image gallery.  
The application is developed following a traditional server-side web architecture, where each user interaction generates a new HTTP request and the server returns a complete HTML page.

The system supports user registration and authentication through public login and signup forms with validation of email format and password confirmation. Each registered user can upload images that are stored on the server file system and described in the database with metadata such as title, creation date, description, and file path.

After authentication, users access a home page that shows two lists of albums: those created by the user and those created by other users. Albums are ordered by creation date. Users can create new albums and associate their images with one or more albums.

Selecting an album opens a dedicated page displaying images in groups of five as thumbnails. Navigation buttons allow browsing through the album content. Selecting a thumbnail opens a page showing the full image, its metadata, and associated comments. Users can add comments to images, while the image owner can also delete the image together with its comments.

The application follows a classical multi-page interaction model in which navigation between pages (home page, album page, and image page) occurs through full page reloads handled by the server.
