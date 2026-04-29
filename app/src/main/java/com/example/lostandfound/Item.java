package com.example.lostandfound;

/**
 * Model class that represents one Lost/Found item record.
 * Each object stores all data for a single post in the app.
 */
public class Item {

    // Unique database ID for this item
    private int id;

    // Whether the post is "Lost" or "Found"
    private String type;

    // Category of the item, such as Electronics, Pets, Wallets, etc.
    private String category;

    // Name of the item or the person posting it
    private String name;

    // Contact phone number for the poster
    private String phone;

    // Description of the item, including identifying details
    private String description;

    // Date/time stamp showing when the item was posted
    private String dateTime;

    // Location where the item was lost or found
    private String location;

    // Local file path or URI string for the uploaded image
    private String imageUri;

    /**
     * Constructor used to create an Item object with all its fields.
     *
     * @param id database ID
     * @param type lost or found
     * @param category item category
     * @param name item or poster name
     * @param phone contact number
     * @param description item description
     * @param dateTime posting date and time
     * @param location lost/found location
     * @param imageUri image file path or URI
     */
    public Item(int id, String type, String category, String name, String phone, String description,
                String dateTime, String location, String imageUri) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.imageUri = imageUri;
    }

    // Returns the database ID
    public int getId() { return id; }

    // Returns whether the item is Lost or Found
    public String getType() { return type; }

    // Returns the category name
    public String getCategory() { return category; }

    // Returns the item/poster name
    public String getName() { return name; }

    // Returns the contact phone number
    public String getPhone() { return phone; }

    // Returns the description text
    public String getDescription() { return description; }

    // Returns the date/time string
    public String getDateTime() { return dateTime; }

    // Returns the location string
    public String getLocation() { return location; }

    // Returns the image file path or URI
    public String getImageUri() { return imageUri; }
}