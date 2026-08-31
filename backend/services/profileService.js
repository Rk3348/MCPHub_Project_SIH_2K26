const dbService = require("./databaseService");

class ProfileService {
  async updateProfile(userId, data) {
    const { name, language, profilePictureUrl } = data;
    // Implementation to call databaseService to update user fields
    return await dbService.updateProfile(userId, { name, language, profilePictureUrl });
  }

  // Placeholder for file storage logic - to be implemented when storage strategy is decided
  async updateProfilePicture(userId, filePath) {
    return await dbService.updateProfile(userId, { profilePictureUrl: filePath });
  }
}

module.exports = new ProfileService();
