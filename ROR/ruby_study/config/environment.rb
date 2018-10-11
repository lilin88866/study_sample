# Load the rails application
require File.expand_path('../application', __FILE__)

# Initialize the rails application
RubyStudy::Application.initialize!
RubyStudy::Application.configure do |variable|
	config.action_controller.session_store = :sctive_record_store
    config.action_controller.session_store = {
	:session_key => "_product_session",
	:secret => "1234"
}
end
