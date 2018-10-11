require 'net/http'
require 'net/https'
class ApplicationController < ActionController::Base
  	protect_from_forgery :secret => "1234"
    


end
