const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const dbService = require("../services/databaseService");

class AuthController {
  async signup(req, res) {
    const { name, email, password, language } = req.body;
    if (!name || !email || !password) {
      return res.status(400).json({ success: false, error: "Missing required fields" });
    }

    try {
      const passwordHash = await bcrypt.hash(password, 10);
      const user = await dbService.createUser({ name, email, password_hash: passwordHash, language });
      
      const token = jwt.sign({ id: user.id, email: user.email }, process.env.JWT_SECRET, { expiresIn: process.env.JWT_EXPIRES_IN });
      
      res.cookie("token", token, { httpOnly: true, secure: process.env.NODE_ENV === "production" });
      res.status(201).json({ success: true, user: { id: user.id, name: user.name, email: user.email, language: user.language } });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async login(req, res) {
    const { email, password } = req.body;
    try {
      const user = await dbService.findUserByEmail(email);
      if (!user || !(await bcrypt.compare(password, user.password_hash))) {
        return res.status(401).json({ success: false, error: "Invalid credentials" });
      }

      const token = jwt.sign({ id: user.id, email: user.email }, process.env.JWT_SECRET, { expiresIn: process.env.JWT_EXPIRES_IN });
      res.cookie("token", token, { httpOnly: true, secure: process.env.NODE_ENV === "production" });
      res.json({ success: true, user: { id: user.id, name: user.name, email: user.email, language: user.language } });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async logout(req, res) {
    res.clearCookie("token");
    res.json({ success: true, message: "Logged out successfully" });
  }

  async getMe(req, res) {
    try {
      const user = await dbService.findUserById(req.user.id);
      if (!user) return res.status(404).json({ success: false, error: "User not found" });
      
      res.json({ success: true, user: { id: user.id, name: user.name, email: user.email, language: user.language } });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async updateProfile(req, res) {
    try {
      const user = await dbService.updateProfile(req.user.id, req.body);
      res.json({ success: true, user });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async addFavoriteCrop(req, res) {
    try {
      await dbService.addFavoriteCrop(req.user.id, req.body.cropId);
      res.json({ success: true });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async removeFavoriteCrop(req, res) {
    try {
      await dbService.removeFavoriteCrop(req.user.id, req.params.cropId);
      res.json({ success: true });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async addPreferredMarket(req, res) {
    try {
      await dbService.addPreferredMarket(req.user.id, req.body.marketId);
      res.json({ success: true });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async removePreferredMarket(req, res) {
    try {
      await dbService.removePreferredMarket(req.user.id, req.params.marketId);
      res.json({ success: true });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async getPreferences(req, res) {
    try {
      const crops = await dbService.getFavoriteCrops(req.user.id);
      const markets = await dbService.getPreferredMarkets(req.user.id);
      res.json({ success: true, crops, markets });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }
}

module.exports = new AuthController();
