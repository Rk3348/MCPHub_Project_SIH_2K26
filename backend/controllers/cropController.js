const marketService = require("../services/marketService");

/**
 * Controller for Crop endpoints
 */
exports.getAllCrops = async (req, res, next) => {
  try {
    const crops = await marketService.getAllCrops();
    res.status(200).json({
      success: true,
      count: crops.length,
      data: crops
    });
  } catch (error) {
    next(error);
  }
};

exports.getCropById = async (req, res, next) => {
  try {
    const { id } = req.params;
    const crop = await marketService.getCropById(id);

    if (!crop) {
      return res.status(404).json({
        success: false,
        message: `Crop with id/name '${id}' not found`
      });
    }

    res.status(200).json({
      success: true,
      data: crop
    });
  } catch (error) {
    next(error);
  }
};
